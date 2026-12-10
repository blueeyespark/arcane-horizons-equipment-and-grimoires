package com.blueeyespark.schoolequipment.storage;

/** Client-independent acknowledgement state, including a permanent floor for expired replies. */
public final class ArchiveReplyGate {
   private int sequence,pending,applied,expired,remaining;private boolean needsRefresh;
   public boolean busy(){return pending!=0;}
   public boolean needsRefresh(){return needsRefresh;}
   public int begin(){if(busy())return 0;pending=++sequence;remaining=60;needsRefresh=false;return pending;}
   public boolean accept(int reply){
      if(reply<=expired||reply<applied||busy()&&reply!=pending)return false;
      sequence=Math.max(sequence,reply);applied=reply;pending=0;remaining=0;return true;
   }
   /** True once when the pending request expires; subsequent passive replies cannot revive it. */
   public boolean tick(){if(!busy()||--remaining>0)return false;expired=Math.max(expired,pending);pending=0;needsRefresh=true;return true;}
}
