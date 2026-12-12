package com.twoyigapps.probe;

/** Fixed registry of approved package-to-transaction adapters. Add new routes only with independently trusted candidates. */
enum UpgradePlan {
    CORE_RC1_TO_FINAL("d87a259124b567b698763d89e136fe269b3801c1866369ce85687b018de0d94c", "v1.0.1-RC1", "v1.0.1");
    final String digest, from, to;
    UpgradePlan(String digest,String from,String to){this.digest=digest;this.from=from;this.to=to;}
    static UpgradePlan lookup(String digest,String from,String to){
        for(UpgradePlan p:values())if(p.digest.equals(digest)&&p.from.equals(from)&&p.to.equals(to))return p;
        return null;
    }
    boolean canPrepare(Journal.State journal,boolean fresh,String health){
        return fresh&&(journal==Journal.State.NONE||journal==Journal.State.ROLLBACK_VERIFIED)
          &&Journal.success(Manager.Operation.STATUS,health)&&from.equals(Journal.version(health))
          &&Journal.line(health,"GSF ID: UNCHANGED")&&ProductInfo.backend(health).equals("v1.1.0");
    }
}
