package dev.companion.dragon;

final class Bond {
    static final int[] GOALS = {0, 10, 30, 70, 150, 300};
    static final String[] NAMES = {"初见","脸熟","玩伴","好友","知己","默契搭档"};
    static int level(int n) {
        int k=0;
        while (k+1<GOALS.length && n>=GOALS[k+1]) k++;
        return k;
    }
    static String summary(int n) {
        int k=level(n);
        return "Lv."+(k+1)+"  "+NAMES[k]+"   ·   "+n+" 次互动"+
            (k+1==GOALS.length ? "   ·   满级" : "   ·   再 "+(GOALS[k+1]-n)+" 次升级");
    }
    static boolean awake(int hour) { return hour>=8 && hour<22; }
    static String hello(boolean cat,int hour,int n,int turn) {
        if (cat) return turn%2==0 ? "喵～来蹭蹭你。" : "尾巴借你当书签？";
        if (turn%3==1) return "看看远处，歇歇眼睛吧。";
        if (turn%3==2) return level(n)>=2 ? "老搭档，今天也辛苦啦！" : "要不要喝口水？";
        if (hour<12) return "早呀，今天从哪一页开始？";
        if (hour<14) return "午安，给自己放个小假吧。";
        if (hour<18) return "下午好，伸个懒腰吧～";
        return "晚上好，今天过得怎么样？";
    }
    static String pack(int... fields) {
        StringBuilder code = new StringBuilder("DG1");
        for(int value:fields) code.append('-').append(value);
        return code.toString();
    }
    static int[] unpack(String code) {
        if(code.length()>128) throw new IllegalArgumentException();
        String[] parts=code.trim().split("-",-1);
        int[] max={99999999,99999999,144,10000,10000,31};
        if(parts.length!=7 || !parts[0].equals("DG1")) throw new IllegalArgumentException();
        int[] data=new int[6];
        for(int i=0;i<data.length;i++) {
            if(!parts[i+1].matches("[0-9]{1,8}")) throw new IllegalArgumentException();
            data[i]=Integer.parseInt(parts[i+1]);
            if(data[i]>max[i]) throw new IllegalArgumentException();
        }
        if(data[2]<56 || data[2]%4!=0) throw new IllegalArgumentException();
        return data;
    }
}
