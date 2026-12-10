package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record MentorshipSnapshotPacket(UUID bookId,UUID requestId,int revision,List<Mentorship.Row> rows,boolean readOnly,boolean eligibilityAvailable,boolean mentorEligible,String notice,PracticalTrials.Kind kind,Set<UUID> rewarded){
   public MentorshipSnapshotPacket(UUID bookId,UUID requestId,int revision,List<Mentorship.Row> rows,boolean readOnly,boolean eligibilityAvailable,boolean mentorEligible,String notice,PracticalTrials.Kind kind){this(bookId,requestId,revision,rows,readOnly,eligibilityAvailable,mentorEligible,notice,kind,Set.of());}
   public MentorshipSnapshotPacket(UUID bookId,UUID requestId,int revision,List<Mentorship.Row> rows,boolean readOnly,boolean eligibilityAvailable,boolean mentorEligible,String notice){this(bookId,requestId,revision,rows,readOnly,eligibilityAvailable,mentorEligible,notice,PracticalTrials.Kind.FINISHER);}
   public MentorshipSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(kind);rows=List.copyOf(rows);rewarded=Set.copyOf(rewarded);notice=ResearchLeads.clean(Objects.requireNonNull(notice),192);
      if(rewarded.size()>Mentorship.MAX_ROWS||!rows.stream().filter(row->row.phase()==Mentorship.Phase.COMPLETE).map(Mentorship.Row::id).collect(java.util.stream.Collectors.toSet()).containsAll(rewarded))throw new IllegalArgumentException("Unproven mentorship reward snapshot");
      if(!Mentorship.identity(bookId)||!Mentorship.identity(requestId)||revision<0||rows.size()>Mentorship.MAX_ROWS||rows.stream().map(Mentorship.Row::id).distinct().count()!=rows.size()
         ||rows.stream().anyMatch(row->row.kind()!=kind)||readOnly&&(revision!=0||!rows.isEmpty()||eligibilityAvailable||mentorEligible)||mentorEligible&&!eligibilityAvailable||!rows.isEmpty()&&revision<1)throw new IllegalArgumentException("Invalid mentorship snapshot");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(MentorshipSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeBoolean(p.readOnly);b.writeBoolean(p.eligibilityAvailable);b.writeBoolean(p.mentorEligible);b.writeUtf(p.notice,192);b.writeEnum(p.kind);b.writeVarInt(p.rows.size());
      for(var row:p.rows){
         b.writeUUID(row.id());b.writeUUID(row.mentor());b.writeUUID(row.student());b.writeUtf(row.mentorName(),32);b.writeUtf(row.studentName(),32);b.writeEnum(row.phase());b.writeVarLong(row.invitedAt());b.writeVarLong(row.acceptedAt());b.writeVarLong(row.completedAt());b.writeBoolean(row.proof()!=null);b.writeEnum(row.kind());
         if(row.proof()!=null){var proof=row.proof();b.writeUUID(proof.victim());b.writeResourceLocation(proof.creature());b.writeResourceLocation(proof.spell());b.writeVarLong(proof.tick());}
      }
      b.writeVarInt(p.rewarded.size());p.rewarded.stream().sorted().forEach(b::writeUUID);
   }
   public static MentorshipSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=b.readVarInt();boolean readOnly=b.readBoolean(),available=b.readBoolean(),eligible=b.readBoolean();String notice=b.readUtf(192);var kind=b.readEnum(PracticalTrials.Kind.class);int count=b.readVarInt();
      if(count<0||count>Mentorship.MAX_ROWS)throw new IllegalArgumentException("Mentorship row bound");List<Mentorship.Row> rows=new ArrayList<>();
      for(int i=0;i<count;i++){
         UUID id=b.readUUID(),mentor=b.readUUID(),student=b.readUUID();String mentorName=b.readUtf(32),studentName=b.readUtf(32);var phase=b.readEnum(Mentorship.Phase.class);long invited=b.readVarLong(),accepted=b.readVarLong(),completed=b.readVarLong();PracticalTrials.Proof proof=null;
         boolean hasProof=b.readBoolean();var rowKind=b.readEnum(PracticalTrials.Kind.class);if(hasProof)proof=new PracticalTrials.Proof(b.readUUID(),b.readResourceLocation(),b.readResourceLocation(),b.readVarLong());
         rows.add(new Mentorship.Row(id,mentor,student,mentorName,studentName,phase,invited,accepted,completed,proof,rowKind));
      }
      int paidCount=b.readVarInt();if(paidCount<0||paidCount>Mentorship.MAX_ROWS)throw new IllegalArgumentException("Mentorship receipt bound");var paid=new HashSet<UUID>();for(int i=0;i<paidCount;i++)if(!paid.add(b.readUUID()))throw new IllegalArgumentException("Duplicate mentorship receipt");
      return new MentorshipSnapshotPacket(book,request,revision,rows,readOnly,available,eligible,notice,kind,paid);
   }
   public static void handle(MentorshipSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.MentorshipScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
