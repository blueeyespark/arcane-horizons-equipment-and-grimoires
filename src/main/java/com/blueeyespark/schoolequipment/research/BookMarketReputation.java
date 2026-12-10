package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Bounded player/world loyalty earned only by trusted successful book-market checkouts. */
public final class BookMarketReputation extends SavedData {
   public static final int VERSION=1,MAX_PLAYERS=2048,MAX_POINTS=100,DAILY_LIMIT=4;
   public static final String STORAGE_NAME="arcane_horizons_book_market_reputation";
   private static final UUID ZERO=new UUID(0,0);
   public record View(int points,int earnedToday,int remaining,int discountPercent,String rank,boolean readOnly){
      public View {
         Objects.requireNonNull(rank);
         if(points<0||points>MAX_POINTS||earnedToday<0||earnedToday>DAILY_LIMIT||earnedToday>points
               ||remaining<0||remaining>DAILY_LIMIT||discountPercent<0||discountPercent>3
               ||(readOnly?(points!=0||earnedToday!=0||remaining!=0||discountPercent!=0||!rank.equals("Unavailable"))
                  :(discountPercent!=percent(points)||!rank.equals(title(points))||remaining!=(points==MAX_POINTS?0:DAILY_LIMIT-earnedToday))))
            throw new IllegalArgumentException("Invalid book-market reputation view");
      }
   }
   private static final class Owner {
      int points;long window;
      final Set<UUID> tokens=new LinkedHashSet<>();
   }
   private final Map<UUID,Owner> players=new HashMap<>();
   private CompoundTag preserved;
   public BookMarketReputation(){}
   public static BookMarketReputation get(ServerLevel level){
      return level.getServer().overworld().getDataStorage().computeIfAbsent(BookMarketReputation::load,BookMarketReputation::new,STORAGE_NAME);
   }
   public boolean readOnly(){return preserved!=null;}
   private static int percent(int points){return points>=60?3:points>=30?2:points>=10?1:0;}
   private static String title(int points){return points>=60?"Patron":points>=30?"Trusted":points>=10?"Regular":"Newcomer";}
   private static View unavailable(){return new View(0,0,0,0,"Unavailable",true);}
   public View view(UUID player,long now){
      if(player==null||player.equals(ZERO)||now<0||readOnly())return unavailable();
      Owner owner=players.get(player);int points=owner==null?0:owner.points;
      int earned=owner==null||now/24000>owner.window?0:owner.tokens.size();
      return new View(points,earned,points==MAX_POINTS?0:DAILY_LIMIT-earned,percent(points),title(points),false);
   }
   /** Never call for snapshots, failed purchases, refunds, salvage or normal villager trades. */
   public boolean recordPurchase(UUID player,UUID offerToken,long now){
      if(readOnly()||player==null||offerToken==null||player.equals(ZERO)||offerToken.equals(ZERO)||now<0)return false;
      Owner owner=players.get(player);long window=now/24000;
      if(owner!=null){
         if(owner.points>=MAX_POINTS)return false;
         if(window<=owner.window&&(owner.tokens.size()>=DAILY_LIMIT||owner.tokens.contains(offerToken)))return false;
      }else if(players.size()>=MAX_PLAYERS)return false;
      // Preflight is complete; failed and duplicate records leave ownership, quota and dirty state untouched.
      if(owner==null){owner=new Owner();players.put(player,owner);}
      if(window>owner.window){owner.tokens.clear();owner.window=window;}
      owner.tokens.add(offerToken);owner.points++;setDirty();return true;
   }
   /** Round the reduction down. Positive prices never become free, including tiny prices. */
   public static int discount(int base,int percent){
      if(base<0||percent<0||percent>3)throw new IllegalArgumentException("Invalid reputation price terms");
      return base==0?0:(int)Math.max(1L,(long)base-(long)base*percent/100L);
   }
   @Override public CompoundTag save(CompoundTag root){
      if(readOnly())return preserved.copy();
      root.putInt("Version",VERSION);ListTag owners=new ListTag();
      players.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(pair->{
         Owner state=pair.getValue();CompoundTag row=new CompoundTag();row.putUUID("Player",pair.getKey());
         row.putInt("Points",state.points);row.putLong("Window",state.window);ListTag tokens=new ListTag();
         state.tokens.stream().sorted().forEach(token->tokens.add(NbtUtils.createUUID(token)));
         row.put("Tokens",tokens);owners.add(row);
      });root.put("Players",owners);return root;
   }
   private static boolean list(CompoundTag root,String key,int type){return root.get(key) instanceof ListTag list&&(list.isEmpty()||list.getElementType()==type);}
   public static BookMarketReputation load(CompoundTag root){
      BookMarketReputation data=new BookMarketReputation();
      try{
         if(!root.getAllKeys().equals(Set.of("Version","Players"))||!root.contains("Version",Tag.TAG_INT)||root.getInt("Version")!=VERSION||!list(root,"Players",Tag.TAG_COMPOUND))
            throw new IllegalArgumentException("Reputation root schema");
         ListTag owners=root.getList("Players",Tag.TAG_COMPOUND);if(owners.size()>MAX_PLAYERS)throw new IllegalArgumentException("Reputation owner bound");
         for(Tag raw:owners){CompoundTag row=(CompoundTag)raw;
            if(!row.getAllKeys().equals(Set.of("Player","Points","Window","Tokens"))||!row.hasUUID("Player")||!row.contains("Points",Tag.TAG_INT)||!row.contains("Window",Tag.TAG_LONG)||!list(row,"Tokens",Tag.TAG_INT_ARRAY))
               throw new IllegalArgumentException("Reputation owner schema");
            UUID player=row.getUUID("Player");Owner state=new Owner();state.points=row.getInt("Points");state.window=row.getLong("Window");
            ListTag tokens=row.getList("Tokens",Tag.TAG_INT_ARRAY);
            if(player.equals(ZERO)||data.players.containsKey(player)||state.points<0||state.points>MAX_POINTS||state.window<0||tokens.size()>DAILY_LIMIT||tokens.size()>state.points)
               throw new IllegalArgumentException("Reputation owner bounds");
            for(Tag rawToken:tokens){UUID token=NbtUtils.loadUUID(rawToken);if(token.equals(ZERO)||!state.tokens.add(token))throw new IllegalArgumentException("Reputation duplicate token");}
            data.players.put(player,state);
         }
      }catch(RuntimeException invalid){data.players.clear();data.preserved=root.copy();}
      return data;
   }
}
