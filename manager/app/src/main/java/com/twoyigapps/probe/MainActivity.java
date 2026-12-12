package com.twoyigapps.probe;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.ProgressBar;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Native UI only. All privileged actions remain fixed Manager operations. */
public final class MainActivity extends Activity {
    private static final int INK=0xff17233a, MUTED=0xff52647b, BLUE=0xff225cc4, GREEN=0xff186840, AMBER=0xff925100, BG=0xffeff4fa;
    private static final int EXPORT=34, INSPECT_PACKAGE=35, BACKUP_IMPORT=36, BACKUP_EXPORT=37;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final EnumMap<Manager.Operation,Button> actions=new EnumMap<>(Manager.Operation.class);
    private final LinearLayout[] pages=new LinearLayout[4];
    private final Button[] tabs=new Button[4];
    private TextView headline, details, transaction, log, busyText, historyTitle, advice, stepHint;
    private TextView[] metrics=new TextView[8];
    private ProgressBar progress;
    private Button refresh, copy, export, historyButton, clearHistory, inspectPackage;
    private TextView packageResult, backupNotice, backupSelection;
    private Button backupCreate,backupBrowse,backupImport,backupExport,backupCheck;
    private String selectedBackup="",pendingBackupExport="";
    private java.util.List<ScriptBackup.Entry> backupEntries=java.util.Collections.emptyList();
    private Button guideRefresh;
    private UpgradePlan selectedPlan;
    private ScrollView scroll;
    private Journal.State journal=Journal.State.UNKNOWN;
    private String healthResult="", backupResult="", lastLog="尚未执行检测。", exportText="";
    private boolean detailed=false;
    private Button detailButton;
    private boolean running=false, paused=false, stale=true, hasLog=false, healthFresh=false;
    private long epoch=0, healthTime=0, backupTime=0;
    private String activeOperation="", shownLog="尚未执行检测。", shownTitle="最近一次执行结果";
    private History history=new History();
    private int page=0;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(4),0,dp(6));return t;}
    private LinearLayout card(LinearLayout parent){LinearLayout c=column();c.setBackground(bg(Color.WHITE,16));c.setPadding(dp(16),dp(12),dp(16),dp(12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);parent.addView(c,p);return c;}
    private void styleButton(Button b,boolean primary){
        StateListDrawable d=new StateListDrawable();d.addState(new int[]{-android.R.attr.state_enabled},bg(0xfff0f2f5,10));d.addState(new int[]{android.R.attr.state_pressed},bg(primary?0xff194aa2:0xffd3dff1,10));d.addState(new int[]{},bg(primary?BLUE:0xffe4eaf4,10));b.setBackgroundTintList(null);b.setBackground(d);b.setElevation(0);b.setStateListAnimator(null);b.setMinHeight(dp(48));b.setPadding(dp(10),dp(8),dp(10),dp(8));
        b.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xff9aa5b2,primary?Color.WHITE:INK}));
    }
    private Button button(LinearLayout p,String title,Runnable callback){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(15);styleButton(b,false);LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.topMargin=dp(6);p.addView(b,params);b.setOnClickListener(v->callback.run());return b;}
    private String time(long t){return t>0?new java.text.SimpleDateFormat("MM-dd HH:mm:ss",java.util.Locale.getDefault()).format(new java.util.Date(t)):"未检测";}
    private String historyLabel(History.Entry e){return time(e.time)+" · "+DisplayState.operation(e.kind==History.Kind.REFRESH?null:Manager.Operation.valueOf(e.kind.name()))+" · "+(e.ok?"完成":"未确认");}
    private void saveHistory(){getSharedPreferences("redacted_history",MODE_PRIVATE).edit().putString("entries",history.encode()).apply();}
    private void selectHistory(History.Entry e){detailed=false;shownLog=e.text;shownTitle=historyLabel(e);hasLog=true;show(2);render();}
    private void chooseHistory(){if(history.size()==0)return;String[] names=new String[history.size()];for(int i=0;i<names.length;i++)names[i]=historyLabel(history.get(i));new AlertDialog.Builder(this).setTitle("本地脱敏历史（最近20条）").setItems(names,(d,w)->selectHistory(history.get(w))).setNegativeButton("取消",null).show();}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        try{history=History.decode(getSharedPreferences("redacted_history",MODE_PRIVATE).getString("entries",""));}catch(RuntimeException ignored){history=new History();}
        if(history.size()>0){History.Entry e=history.get(0);lastLog=e.text;shownLog=e.text;shownTitle=historyLabel(e);hasLog=true;}
        LinearLayout root=column();root.setBackgroundColor(BG);root.setPadding(dp(14),dp(12),dp(14),dp(6));setContentView(root);
        root.addView(text("GApps 管理中心",25,INK,true));root.addView(text("Twoyi · "+BuildConfig.VERSION_NAME,13,MUTED,false));
        busyText=text("请先刷新设备状态（手动请求 Root）",13,MUTED,false);root.addView(busyText);progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setIndeterminate(true);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(5)));
        scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout body=column();scroll.addView(body);for(int i=0;i<pages.length;i++){pages[i]=column();body.addView(pages[i]);}
        makeHome();makeManage();makeLogs();makeSettings();
        LinearLayout nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);root.addView(nav);
        String[] titles={"⌂\n首页","▤\n管理","≡\n日志","⚙\n设置"};for(int i=0;i<4;i++){final int idx=i;Button b=new Button(this);b.setText(titles[i]);b.setAllCaps(false);b.setTextSize(13);b.setMinimumWidth(0);b.setMinWidth(0);b.setContentDescription(titles[i].substring(2));styleButton(b,false);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-2,1);np.setMargins(dp(2),0,dp(2),0);nav.addView(b,np);tabs[i]=b;b.setOnClickListener(v->show(idx));}
        show(0);render();
    }
    private void makeHome(){
        LinearLayout c=card(pages[0]);headline=text("状态未检测",20,INK,true);c.addView(headline);details=text("",15,MUTED,false);c.addView(details);
        String[] labels={"Core 版本","Root 权限","组件完整性","GSF ID","事务状态","兼容备份诊断","旧版外部回传","管理后端"};
        for(int i=0;i<labels.length;i++){LinearLayout row=new LinearLayout(this);row.setPadding(0,dp(3),0,dp(3));TextView label=text(labels[i],14,MUTED,false);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));metrics[i]=text("未确认",14,INK,true);metrics[i].setGravity(android.view.Gravity.END);row.addView(metrics[i],new LinearLayout.LayoutParams(0,-2,1));c.addView(row);}
        refresh=button(c,"刷新设备状态",()->run(null));styleButton(refresh,true);
        LinearLayout quick=card(pages[0]);quick.addView(text("日常检查",18,INK,true));add(quick,"检测 Root 与 Google 组件",Manager.Operation.ROOT,null);add(quick,"健康检查（只读 Core）",Manager.Operation.STATUS,null);
        quick.addView(text("组件检查不等于 Google 官方设备认证，也不代表所有应用均可运行。",13,MUTED,false));
        button(quick,"进入版本与备份管理",()->show(1));
    }
    private void makeManage(){
        LinearLayout pkg=card(pages[1]);pkg.addView(text("版本维护向导",18,INK,true));
        transaction=text("",15,INK,false);pkg.addView(transaction);stepHint=text("",14,BLUE,true);pkg.addView(stepHint);
        guideRefresh=button(pkg,"刷新设备状态",()->run(null));styleButton(guideRefresh,true);
        pkg.addView(text("离线校验不请求 Root；仅支持受信任差异包，不执行外部脚本。保留备份，不同时运行其他管理工具。",14,MUTED,false));
        inspectPackage=button(pkg,"选择升级包并校验",()->{if(running)return;selectedPlan=null;packageResult.setTextColor(MUTED);packageResult.setText("尚未完成校验。");render();Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivityForResult(i,INSPECT_PACKAGE);}catch(Exception e){packageResult.setText("文件选择器不可用。");}});
        packageResult=text("尚未选择升级包。",14,MUTED,false);pkg.addView(packageResult);
        LinearLayout t=pkg;
        add(t,"1. 准备升级",Manager.Operation.PREPARE_UPGRADE,"校验并保留旧事务，创建新备份；不替换 Core 文件。若有上一轮回滚，需先完成回滚验证。");
        add(t,"2. 执行升级",Manager.Operation.APPLY_UPGRADE,"执行已准备事务；使用与升级包内容一致的已校验内置候选文件。之后完整重启两仪。");
        add(t,"3. 验证升级",Manager.Operation.VERIFY_UPGRADE,"仅在已完整重启两仪并实际打开商店及应用后继续。本操作不能证明已重启。");
        add(t,"按需回滚至原版本",Manager.Operation.ROLLBACK,"恢复本次事务的受信任旧版本；之后完整重启两仪。");
        add(t,"5. 验证回滚",Manager.Operation.VERIFY_ROLLBACK,"仅在已完整重启两仪并实测商店及应用后继续；确认后将记录本次事务的版本验证结果，不代表自动检测到重启。");
        add(t,"恢复中断事务",Manager.Operation.RECOVER_INTERRUPTED,"仅适用于确认没有仍在运行的中断事务。按持久状态恢复旧版或验证已提交版本。保留所有历史备份；不要为测试故意中断。");
        button(t,"查看最近执行结果",()->show(2));
        LinearLayout b=card(pages[1]);b.addView(text("独立备份管理",18,INK,true));
        b.addView(text("仅备份 Core 的 10 个受信任模块脚本及元数据文件，不包含 Google 账户、设备 ID、应用数据或 APK。导入仅保存已校验归档，不恢复到运行环境。",14,MUTED,false));
        backupCreate=button(b,"创建当前 Core 脚本备份",()->{if(!running)new AlertDialog.Builder(this).setTitle("创建脚本备份").setMessage("请求 Root，锁定并检查当前 Core 后保存归档；不修改 Core 或 Google 数据。请勿同时运行其他管理工具。").setNegativeButton("取消",null).setPositiveButton("创建",(d,w)->runBackup("create",null,"")).show();});
        backupBrowse=button(b,"查看本地备份列表",()->runBackup("list",null,""));
        backupImport=button(b,"导入并校验外部备份",()->openBackupPicker(false));
        backupSelection=text("未选择本地备份",14,INK,true);b.addView(backupSelection);
        backupCheck=button(b,"校验所选备份",()->runBackup("verify",null,selectedBackup));
        backupExport=button(b,"导出所选备份",()->openBackupPicker(true));
        backupNotice=text("尚未检查本地备份。归档存于应用私有空间，请将重要备份导出到两仪之外；卸载或清除数据会丢失本地归档。",14,MUTED,false);b.addView(backupNotice);
        b.addView(text("旧版兼容诊断独立保留；历史 TAR 及事务备份不会迁移、覆盖或删除。新版导入仅支持 TWY-BACKUP/1。",13,MUTED,false));
        add(b,"兼容备份与完整诊断",Manager.Operation.BACKUP,"沿用旧版诊断，保留历史 TAR，不执行实际升级或回滚。");
        LinearLayout cap=card(pages[1]);cap.addView(text("管理能力与兼容性",18,INK,true));cap.addView(text("检查受信任后端、支持范围和正式命名迁移前置条件。仅预检，不安装或修改模块。",14,MUTED,false));add(cap,"检查管理能力与迁移条件",Manager.Operation.CAPABILITY,null);
        add(cap,"后端迁移安全演练",Manager.Operation.MIGRATION_DRILL,"仅在独立临时目录模拟后端元数据替换、回滚及中断恢复，不修改已安装模块。请先确认商店和应用正常。");
        cap.addView(text("后端命名迁移仅替换受信任的模块元数据，保留原后端模块 ID、脚本及历史备份。完成后需重启两仪验证。",13,MUTED,false));
        add(cap,"迁移管理后端",Manager.Operation.MIGRATE_BACKEND,"确认已完成隔离演练、回滚验证（如适用），商店和应用正常，且没有其他管理工具正在执行。将备份原后端元数据并替换为正式命名，保留全部脚本和 Google 数据。迁移后完整重启两仪。");
        add(cap,"验证后端迁移状态",Manager.Operation.VERIFY_BACKEND,"仅检查当前元数据及私有备份。若刚迁移或回滚，请先完整重启两仪并验证商店和应用；此检查不证明已经重启。");
        add(cap,"回滚管理后端",Manager.Operation.ROLLBACK_BACKEND,"仅恢复本工具保留的原后端元数据；不会删除备份。回滚后完整重启两仪并验证。");

    }
    private void makeLogs(){
        LinearLayout c=card(pages[2]);historyTitle=text(shownTitle,18,INK,true);c.addView(historyTitle);c.addView(text("仅保存应用已过滤的固定脱敏结果，最多20条。历史记录不是当前设备状态。",13,MUTED,false));
        historyButton=button(c,"查看历史记录",()->chooseHistory());clearHistory=button(c,"清空本地日志历史",()->new AlertDialog.Builder(this).setTitle("清空日志历史？").setMessage("仅删除 APK 私有日志，不删除脚本备份或事务记录。已导出的文件不受影响。").setNegativeButton("取消",null).setPositiveButton("清空",(d,w)->{if(running)return;history.clear();saveHistory();lastLog=shownLog="暂无日志。";shownTitle="最近一次执行结果";hasLog=false;render();}).show());
        advice=text("",14,AMBER,true);c.addView(advice);
        detailButton=button(c,"查看详细诊断",()->{detailed=!detailed;render();});
        log=text(shownLog,13,INK,false);log.setTextIsSelectable(true);log.setTypeface(Typeface.MONOSPACE);c.addView(log);
        copy=button(c,"复制脱敏日志",()->{ClipboardManager m=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);m.setPrimaryClip(ClipData.newPlainText("GApps diagnostic",shownLog));Toast.makeText(this,"已复制脱敏日志",Toast.LENGTH_SHORT).show();});
        export=button(c,"导出脱敏日志",()->{exportText=shownLog;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(Intent.EXTRA_TITLE,"Twoyi-GApps-diagnostic.txt");try{startActivityForResult(i,EXPORT);}catch(Exception e){exportText="";Toast.makeText(this,"文件选择器不可用",Toast.LENGTH_SHORT).show();}});
    }
    private void makeSettings(){LinearLayout c=card(pages[3]);c.addView(text("关于应用",18,INK,true));c.addView(text("Twoyi GApps Manager · "+BuildConfig.VERSION_NAME+"\n\n适用于两仪 Android 环境的非官方 GApps 管理工具，提供组件检查、模块脚本备份与受支持的版本维护。\n\n原生界面，无网络权限；仅在主动检测或管理时请求 Root。\n\n上游 LiteGapps：wahyu6070。",15,MUTED,false));
        LinearLayout deploy=card(pages[3]);deploy.addView(text("使用帮助",18,INK,true));
        deploy.addView(text("首次使用：安装与当前环境兼容的 GApps Core 和管理后端，完成两仪重启后，在首页刷新状态。请按照项目部署指南操作。",14,MUTED,false));
        deploy.addView(text("日常维护：保持核心模块和管理后端启用。不要在正常运行的环境中直接重装模块。历史备份不会自动清理，请将重要备份保存至两仪之外。",14,MUTED,false));
        deploy.addView(text("版本维护：选择受信任差异包后，可启动与其匹配的内置事务维护路线；不直接安装外部包中的脚本，也不支持任意升级包。完整系统备份及跨重装 Google 注册状态恢复尚不支持。",14,MUTED,false));
        LinearLayout registration=card(pages[3]);registration.addView(text("Google 注册辅助",18,INK,true));registration.addView(text("若商店提示设备未认证，可在官方页面按要求注册自己的 GSF ID。注册不等同于 Play Protect 设备认证，也不保证服务可用。本应用不展示或导出原始 ID、不提交注册、不修改标识。后端仅进行一致性检查。",14,MUTED,false));
        button(registration,"复制 Google 官方注册网址",()->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Google official registration","https://www.google.com/android/uncertified/"));Toast.makeText(this,"已复制官方注册网址",Toast.LENGTH_SHORT).show();});
    }
    private void add(LinearLayout p,String title,Manager.Operation op,String confirm){Button b=button(p,title,()->{if(running||!allowed(op))return;if(confirm==null)run(op);else new AlertDialog.Builder(this).setTitle(title).setMessage(confirm+"\n\n确认没有其他管理操作正在运行？").setNegativeButton("取消",null).setPositiveButton(op==Manager.Operation.VERIFY_UPGRADE||op==Manager.Operation.VERIFY_ROLLBACK?"已重启并验证应用":"确认执行",(d,w)->run(op)).show();});actions.put(op,b);}
    private boolean allowed(Manager.Operation op){if(running)return false;if(op.transaction()&&VersionGuide.next(journal,!stale,healthFresh,healthResult,selectedPlan).operation!=op)return false;if(op==Manager.Operation.PREPARE_UPGRADE)return !stale&&selectedPlan!=null&&selectedPlan.canPrepare(journal,healthFresh,healthResult);if(op==Manager.Operation.ROOT||op==Manager.Operation.CAPABILITY)return true;if(op.migration()) {if(stale||!journal.permits(op)||!healthFresh)return false;String backend=ProductInfo.backend(healthResult);if(op==Manager.Operation.MIGRATE_BACKEND)return backend.equals("v1.1-beta2（兼容）");if(op==Manager.Operation.ROLLBACK_BACKEND)return backend.equals("v1.1.0");return !backend.equals("未确认");}return !stale&&journal.permits(op);}
    private void show(int index){page=index;for(int i=0;i<4;i++){pages[i].setVisibility(i==index?View.VISIBLE:View.GONE);styleButton(tabs[i],i==index);}scroll.post(()->scroll.scrollTo(0,0));}
    private void render(){
        boolean healthy=Journal.success(Manager.Operation.STATUS,healthResult)||Journal.success(Manager.Operation.BACKUP,healthResult);
        boolean live=healthy&&healthFresh&&!stale&&!running;
        headline.setText(running?"正在执行":stale?"状态待刷新":live?"Core 检查通过":"Core 状态未确认");headline.setTextColor(live?GREEN:INK);
        details.setText(healthTime>0?"最近检测："+time(healthTime)+(live?" · 当前会话有效":" · 历史结果，需刷新"):"尚未完成 Core 检测");
        String version=Journal.version(healthResult);String gsf=Journal.line(healthResult,"GSF ID: UNCHANGED")?"未变化":"未确认";
        String old=healthTime>0&&!live?"（上次）":"";
        String[] values={version+(!version.equals("未确认")?old:""),!stale&&journal!=Journal.State.UNKNOWN?"已验证":"未确认",healthy?"通过"+old:"未确认",gsf.equals("未变化")?gsf+old:gsf,journal.label+(stale?"（待刷新）":""),Journal.success(Manager.Operation.BACKUP,backupResult)?"已校验（"+time(backupTime)+"）":"未检测",Journal.line(backupResult,"ROUNDTRIP: PASS (exact byte match; no restore performed)")?"上次通过":Journal.line(backupResult,"ROUNDTRIP: REJECTED; preserve returned file")?"上次拒绝":"未确认",live?ProductInfo.backend(healthResult):"未确认"};
        for(int i=0;i<values.length;i++){metrics[i].setText(values[i]);metrics[i].setTextColor(live&&(i==2||i==3&&gsf.equals("未变化"))||!stale&&i==1&&journal!=Journal.State.UNKNOWN?GREEN:INK);}
        VersionGuide.Step step=VersionGuide.next(journal,!stale&&!running,healthFresh,healthResult,selectedPlan);
        transaction.setText("当前："+journal.label+(stale?"（请刷新）":""));
        transaction.setTextColor(!stale&&!running&&journal.interrupted()?AMBER:INK);
        stepHint.setText(running?"操作进行中，请勿关闭两仪。":step.hint);
        guideRefresh.setVisibility(!running&&(step==VersionGuide.Step.REFRESH||step==VersionGuide.Step.BLOCKED)?View.VISIBLE:View.GONE);
        guideRefresh.setEnabled(!running);
        inspectPackage.setVisibility(!running&&(step==VersionGuide.Step.CHOOSE||step==VersionGuide.Step.PREPARE)?View.VISIBLE:View.GONE);
        inspectPackage.setEnabled(!running);
        packageResult.setVisibility(selectedPlan!=null||step==VersionGuide.Step.CHOOSE||step==VersionGuide.Step.PREPARE||step==VersionGuide.Step.REFRESH?View.VISIBLE:View.GONE);
        refresh.setEnabled(!running);copy.setEnabled(!running&&hasLog);export.setEnabled(!running&&hasLog);historyButton.setEnabled(!running&&history.size()>0);clearHistory.setEnabled(!running&&history.size()>0);historyButton.setText("查看历史记录（"+history.size()+"/20）");
        for(Manager.Operation op:actions.keySet()){
            Button b=actions.get(op);b.setEnabled(allowed(op));
            if(op.transaction()){b.setVisibility(!running&&op==step.operation?View.VISIBLE:View.GONE);styleButton(b,op!=Manager.Operation.ROLLBACK);}
        }
        backupCreate.setEnabled(!running);backupBrowse.setEnabled(!running);backupImport.setEnabled(!running);
        backupCheck.setEnabled(!running&&!selectedBackup.isEmpty());backupExport.setEnabled(!running&&!selectedBackup.isEmpty());
        busyText.setText(running?activeOperation+"：正在校验及执行，请勿关闭两仪。":stale?"状态待刷新；事务按钮已锁定，历史结果仅供参考。":"已读取事务状态；操作仍需后端校验。");progress.setVisibility(running?View.VISIBLE:View.GONE);historyTitle.setText(shownTitle);String hint=DisplayState.advice(shownLog);advice.setText(hint);advice.setVisibility(hint.isEmpty()?View.GONE:View.VISIBLE);detailButton.setText(detailed?"收起详细诊断":"查看详细诊断");log.setText(detailed?shownLog:ProductInfo.summary(shownLog));
    }
    private static Journal.State safeQuery(){try{return Journal.query();}catch(Exception e){return Journal.State.UNKNOWN;}}
    private void run(Manager.Operation op){
        if(running||(op!=null&&!allowed(op)))return;final UpgradePlan plan=op==Manager.Operation.PREPARE_UPGRADE?selectedPlan:null;if(plan!=null){selectedPlan=null;packageResult.setTextColor(MUTED);packageResult.setText("已提交准备请求；新一轮请重新选择升级包。");}running=true;stale=true;healthFresh=false;activeOperation=DisplayState.operation(op);final long startEpoch=epoch;render();
        worker.submit(()->{
            Journal.State next=Journal.State.UNKNOWN;String result="",freshHealth="",freshBackup="";boolean ok=false;
            try{
                // Read persistent state immediately before each non-root action. Backend separately rechecks under its own lock.
                next=safeQuery();
                if(op==null){result="事务状态："+next.label+"\nJOURNAL STATE: "+next.name();ok=next!=Journal.State.UNKNOWN;if(next.diagnostic()){freshHealth=Manager.execute(Manager.Operation.STATUS);result+="\n"+freshHealth;ok&=Journal.success(Manager.Operation.STATUS,freshHealth);}}
                else if(op!=Manager.Operation.ROOT&&op!=Manager.Operation.CAPABILITY&&(!next.permits(op)||(op==Manager.Operation.PREPARE_UPGRADE&&next!=Journal.State.NONE&&next!=Journal.State.ROLLBACK_VERIFIED))){result="当前事务状态不允许该操作；未调用事务后端。\nJOURNAL STATE: "+next.name();}
                else{result=Manager.execute(op,plan);ok=Journal.success(op,result);if(op==Manager.Operation.STATUS||op==Manager.Operation.BACKUP)freshHealth=result;if(op==Manager.Operation.BACKUP)freshBackup=result;if(ok)next=safeQuery();}
            }catch(InterruptedException e){Thread.currentThread().interrupt();result="操作中断，结果未确认。保留备份并核实实际事务状态。";ok=false;}catch(Exception e){result="执行失败，结果未确认。检查 KernelSU 授权，保留备份。";ok=false;}
            final Journal.State j=next;final String msg=result,h=freshHealth,b=freshBackup;final boolean valid=ok&&next!=Journal.State.UNKNOWN;
            runOnUiThread(()->{if(isDestroyed()||isFinishing())return;running=false;journal=j;stale=op==Manager.Operation.CAPABILITY||op==Manager.Operation.MIGRATION_DRILL||(op!=null&&op.migration())||!DisplayState.current(valid,paused,startEpoch,epoch);lastLog=shownLog=msg;detailed=false;hasLog=true;long now=System.currentTimeMillis();
                if(!h.isEmpty()){healthResult=h;healthTime=now;healthFresh=!stale&&valid;}if(!b.isEmpty()){backupResult=b;backupTime=now;}if(op!=null&&op.transaction()){backupResult="";backupTime=0;}
                History.Kind kind=op==null?History.Kind.REFRESH:History.Kind.valueOf(op.name());history.add(now,kind,valid,msg);shownTitle=time(now)+" · "+DisplayState.operation(op);saveHistory();render();if(op!=null&&(!op.transaction()||!valid))show(2);});
        });
    }
    private void openBackupPicker(boolean exporting){
        if(running||(exporting&&selectedBackup.isEmpty()))return;
        Intent i=new Intent(exporting?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(exporting?"application/octet-stream":"*/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|(exporting?Intent.FLAG_GRANT_WRITE_URI_PERMISSION:0));
        pendingBackupExport=exporting?selectedBackup:"";if(exporting)i.putExtra(Intent.EXTRA_TITLE,pendingBackupExport);
        try{startActivityForResult(i,exporting?BACKUP_EXPORT:BACKUP_IMPORT);}catch(Exception e){pendingBackupExport="";backupNotice.setText("系统文件选择器不可用。");}
    }
    private void chooseBackup(){
        if(backupEntries.isEmpty()){backupNotice.setText("暂无独立备份。可创建当前 Core 备份，或导入可信归档。");return;}
        String[] labels=new String[backupEntries.size()];for(int i=0;i<labels.length;i++)labels[i]=backupEntries.get(i).label;
        new AlertDialog.Builder(this).setTitle("本地备份（"+labels.length+"）").setItems(labels,(d,w)->{if(running)return;ScriptBackup.Entry e=backupEntries.get(w);selectedBackup=e.valid?e.filename:"";backupSelection.setText(e.valid?"已选择："+e.label:"该备份不可用；原文件保留。");render();}).setNegativeButton("取消",null).show();
    }
    private void runBackup(String task,android.net.Uri uri,String name){
        if(running)return;running=true;activeOperation="独立备份管理";if(task.equals("create")){stale=true;healthFresh=false;}backupNotice.setText("正在处理备份…");render();
        worker.submit(()->{
            String message="备份操作未完成。",choice="",label="";boolean ok=false;java.util.List<ScriptBackup.Entry> entries=java.util.Collections.emptyList();
            try{
                ScriptBackup.Vault vault=new ScriptBackup.Vault(getFilesDir());
                switch(task){
                    case "create": case "import": {
                        ScriptBackup.Archive a;
                        if(task.equals("create"))a=ScriptBackup.capture();
                        else {try(java.io.InputStream in=getContentResolver().openInputStream(uri)){a=ScriptBackup.inspect(ScriptBackup.read(in));}}
                        boolean created=vault.save(a);choice=a.filename();label=a.label();message=(created?"归档已保存并复读校验。":"相同备份已存在，未覆盖。")+"\n可信 Core："+a.version+"\n仅脚本及元数据；未执行恢复。";break;
                    }
                    case "verify":{ScriptBackup.Archive a=vault.load(name);choice=a.filename();label=a.label();message="所选归档校验通过："+a.version+"\n固定文件清单及可信哈希匹配。未执行恢复。";break;}
                    case "export":{ScriptBackup.Archive a=vault.load(name);byte[] bytes=a.bytes();
                        try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new java.io.IOException();out.write(bytes);}
                        try(java.io.InputStream in=getContentResolver().openInputStream(uri)){byte[] back=ScriptBackup.read(in);if(!java.util.Arrays.equals(bytes,back))throw new java.io.IOException();ScriptBackup.inspect(back);}
                        choice=a.filename();label=a.label();message="导出成功，目标文件已复读且字节一致。\n请将文件保存至两仪之外；尚未验证 iOS 回传。";break;}
                    case "list":message="本地列表已重新校验。";break;
                    default:throw new java.io.IOException();
                }
                entries=vault.list();ok=true;
            }catch(Exception e){if(e instanceof InterruptedException)Thread.currentThread().interrupt();message=task.equals("export")?"导出未确认：目标文件可能不完整，原本地归档保留。请重新选择新文件后重试。":task.equals("create")?"创建未通过：检查 Root、Core 健康、事务状态及存储空间。未确认新归档，已有备份保留。":"备份读取或校验未通过：文件可能损坏、格式不受支持或存储不可用。已有备份保留，未执行恢复。";}
            final String msg=message,chosen=choice,chosenLabel=label;final boolean valid=ok;final java.util.List<ScriptBackup.Entry> list=entries;
            runOnUiThread(()->{if(isDestroyed()||isFinishing())return;running=false;backupNotice.setText(msg);backupNotice.setTextColor(valid?GREEN:AMBER);backupEntries=list;if(!chosen.isEmpty()&&valid){selectedBackup=chosen;backupSelection.setText("已选择："+chosenLabel);}else if(!valid||list.stream().noneMatch(e->e.valid&&e.filename.equals(selectedBackup))){selectedBackup="";backupSelection.setText("未选择本地备份");}render();if(valid&&task.equals("list"))chooseBackup();});
        });
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==BACKUP_IMPORT||request==BACKUP_EXPORT){String name=pendingBackupExport;pendingBackupExport="";
            if(result!=RESULT_OK||data==null||data.getData()==null){backupNotice.setText("已取消文件选择；未修改本地备份。");return;}
            if(!"content".equals(data.getData().getScheme())||(request==BACKUP_EXPORT&&name.isEmpty())){backupNotice.setText("文件会话无效，请重新选择。");return;}
            runBackup(request==BACKUP_IMPORT?"import":"export",data.getData(),name);return;
        }if(request==INSPECT_PACKAGE){
            if(running)return;if(result!=RESULT_OK||data==null||data.getData()==null){selectedPlan=null;packageResult.setText("已取消选择，未保留升级许可。");render();return;}
            final android.net.Uri uri=data.getData();if(!"content".equals(uri.getScheme())){packageResult.setText("拒绝：仅支持系统文件选择器提供的内容文件。");return;}
            running=true;stale=true;healthFresh=false;activeOperation="升级包离线校验";packageResult.setText("正在校验…");render();
            worker.submit(()->{UpgradePackage.Result checked;try(java.io.InputStream in=getContentResolver().openInputStream(uri)){checked=UpgradePackage.inspect(in);}catch(Exception e){checked=new UpgradePackage.Result(UpgradePackage.Code.IO);}final UpgradePackage.Result r=checked;runOnUiThread(()->{if(isDestroyed()||isFinishing())return;running=false;selectedPlan=r.plan;packageResult.setText(r.display()+(r.plan!=null?"\n已匹配受信任路线；刷新设备状态后可准备升级。":""));packageResult.setTextColor(r.code==UpgradePackage.Code.PASS?GREEN:AMBER);render();});});return;
        }if(request!=EXPORT)return;String saved=exportText;exportText="";if(result!=RESULT_OK||data==null||data.getData()==null)return;if(saved.isEmpty()){Toast.makeText(this,"导出会话已失效，请重新选择日志导出",Toast.LENGTH_SHORT).show();return;}try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new java.io.IOException();out.write(saved.getBytes(StandardCharsets.UTF_8));Toast.makeText(this,"脱敏日志已导出",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"导出失败",Toast.LENGTH_SHORT).show();}}
    @Override protected void onPause(){super.onPause();paused=true;epoch++;stale=true;healthFresh=false;render();}
    @Override protected void onResume(){super.onResume();paused=false;render();}
    @Override public void onBackPressed(){if(running){Toast.makeText(this,"操作正在执行，请勿关闭",Toast.LENGTH_SHORT).show();return;}if(page!=0)show(0);else super.onBackPressed();}
    @Override protected void onDestroy(){worker.shutdown();super.onDestroy();}
}
