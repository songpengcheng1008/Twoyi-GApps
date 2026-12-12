package com.twoyigapps.probe;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Private, bounded history of already-redacted result strings. Never used for authorization. */
final class History {
    static final int LIMIT=20, MAX_BYTES=16000, MAX_STORE=500000;
    enum Kind { REFRESH, ROOT, STATUS, BACKUP, CAPABILITY, MIGRATION_DRILL, MIGRATE_BACKEND, VERIFY_BACKEND, ROLLBACK_BACKEND, PREPARE_UPGRADE, APPLY_UPGRADE, VERIFY_UPGRADE, ROLLBACK, VERIFY_ROLLBACK, RECOVER_INTERRUPTED }
    static final class Entry {
        final long time; final Kind kind; final boolean ok; final String text;
        Entry(long time,Kind kind,boolean ok,String text){this.time=time;this.kind=kind;this.ok=ok;this.text=text;}
    }
    private final List<Entry> entries=new ArrayList<>();
    int size(){return entries.size();}
    Entry get(int index){return entries.get(index);}
    void clear(){entries.clear();}
    void add(long time,Kind kind,boolean ok,String safeText){
        if(time<=0||kind==null||safeText==null||safeText.isEmpty()||safeText.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES)return;
        entries.add(0,new Entry(time,kind,ok,safeText));if(entries.size()>LIMIT)entries.remove(entries.size()-1);
    }
    String encode(){
        StringBuilder s=new StringBuilder();for(Entry e:entries)s.append(e.time).append('|').append(e.kind.name()).append('|').append(e.ok?'1':'0').append('|').append(Base64.getEncoder().encodeToString(e.text.getBytes(StandardCharsets.UTF_8))).append('\n');return s.toString();
    }
    static History decode(String data){
        History h=new History();if(data==null||data.length()>MAX_STORE)return h;
        for(String line:data.split("\n")){
            if(h.size()>=LIMIT)break;
            try{String[] p=line.split("\\|",-1);if(p.length!=4||(!p[2].equals("0")&&!p[2].equals("1")))continue;
                long time=Long.parseLong(p[0]);Kind kind=Kind.valueOf(p[1]);byte[] b=Base64.getDecoder().decode(p[3]);if(time<=0||b.length==0||b.length>MAX_BYTES)continue;
                String text=new String(b,StandardCharsets.UTF_8);if(!java.util.Arrays.equals(b,text.getBytes(StandardCharsets.UTF_8)))continue;
                h.entries.add(new Entry(time,kind,p[2].equals("1"),text));
            }catch(IllegalArgumentException ignored){}
        }return h;
    }
}
