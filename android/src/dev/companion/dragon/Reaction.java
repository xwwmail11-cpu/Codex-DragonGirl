package dev.companion.dragon;

final class Reaction {
    private long last = -2000;
    private int count;
    private int greeting;
    private static final String[][] LINES = {
        {"我在呀～", "今天过得怎么样？", "要不要伸个懒腰？", "陪你看一会儿书。"},
        {"喵？", "咕噜噜……", "小鱼干呢？", "喵呜～"}
    };

    int tap(long now) {
        count = now - last < 900 ? Math.min(count+1,3) : 1;
        last = now;
        return count;
    }

    String line(boolean maro) {
        if (count == 3) return maro ? "喵！尾巴要打结啦" : "角都要摸歪啦！";
        if (count == 2) return maro ? "再挠挠下巴～" : "嘿嘿，再摸一下～";
        String[] lines = LINES[maro ? 1 : 0];
        greeting = (greeting+1) % lines.length;
        return lines[(greeting+lines.length-1)%lines.length];
    }

    static int bubbleTop(int y, int size, int height, int box, int gap) {
        int above = y - gap - box;
        return Position.clamp(above >= 0 ? above : y+size+gap, height, box);
    }
}
