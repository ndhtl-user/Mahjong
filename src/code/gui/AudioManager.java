package gui;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import model.Wind;
import win.ScoringItem;

import java.util.ArrayList;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一管理多人桌面与结算界面的音效/语音播放。
 */
public class AudioManager {
    private final File audioRoot = new File(System.getProperty("user.dir"), "src\\audio");
    private final Map<String, AudioClip> clipCache = new HashMap<>();
    private final Map<String, String> yakuVoiceMap = createYakuVoiceMap();
    private final List<MediaPlayer> activeVoicePlayers = new ArrayList<>();

    public void playDiscard() {
        playActionClip("mahjong-drop.mp3");
    }

    public void playDraw() {
        playActionClip("mahjong-pick.mp3");
    }

    public void playOpeningDraw() {
        playActionClip("start-pick.mp3");
    }

    public void playActionVoice(String actionName) {
        if (actionName == null || actionName.isBlank()) {
            return;
        }
        playClip(new File(new File(audioRoot, "action"), actionName + ".mp3"));
    }

    public void playAbortiveDrawVoice(String actionName) {
        playActionVoice(actionName);
    }

    public void playPointVoice(String limitText) {
        if (limitText == null || limitText.isBlank()) {
            return;
        }
        String fileName = switch (limitText) {
            case "满贯" -> "point_mangan.mp3";
            case "跳满" -> "point_haneman.mp3";
            case "倍满" -> "point_baiman.mp3";
            case "三倍满" -> "point_sanbaiman.mp3";
            case "累计役满" -> "point_kazoeyakuman.mp3";
            case "役满" -> "point_1x_yakuman.mp3";
            case "2倍役满" -> "point_2x_yakuman.mp3";
            case "3倍役满" -> "point_3x_yakuman.mp3";
            case "4倍役满" -> "point_4x_yakuman.mp3";
            case "5倍役满" -> "point_5x_yakuman.mp3";
            case "6倍役满" -> "point_6x_yakuman.mp3";
            default -> null;
        };
        if (fileName == null) {
            return;
        }
        playClip(new File(new File(audioRoot, "points"), fileName));
    }

    public void playYakuVoice(ScoringItem item, Wind seatWind, Wind prevailingWind, List<ScoringItem> allItems) {
        playYakuVoice(item, seatWind, prevailingWind, allItems, null);
    }

    public void playYakuVoice(ScoringItem item, Wind seatWind, Wind prevailingWind, List<ScoringItem> allItems, Runnable onFinished) {
        if (item == null || item.isYakuman() == false && item.getHan() <= 0) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }
        String fileName = resolveYakuVoiceFileName(item, seatWind, prevailingWind, allItems);
        if (fileName == null || fileName.isBlank()) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }
        playVoiceClip(new File(new File(audioRoot, "yaku"), fileName), onFinished);
    }

    public void stopAll() {
        for (AudioClip clip : clipCache.values()) {
            if (clip == null) {
                continue;
            }
            try {
                clip.stop();
            } catch (Throwable ignored) {
                // 静默跳过，避免退出桌面时因为音频模块状态影响 UI。
            }
        }
        for (MediaPlayer player : new ArrayList<>(activeVoicePlayers)) {
            if (player == null) {
                continue;
            }
            try {
                player.stop();
                player.dispose();
            } catch (Throwable ignored) {
                // 静默跳过。
            }
        }
        activeVoicePlayers.clear();
    }

    private void playActionClip(String fileName) {
        playClip(new File(new File(audioRoot, "action"), fileName));
    }

    private void playClip(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        try {
            String uri = file.toURI().toString();
            AudioClip clip = clipCache.get(uri);
            if (clip == null) {
                clip = new AudioClip(uri);
                clipCache.put(uri, clip);
            }
            clip.play();
        } catch (Throwable ignored) {
            // 若当前运行环境未启用 javafx.media，静默跳过，不影响桌面逻辑。
        }
    }

    private void playVoiceClip(File file, Runnable onFinished) {
        if (file == null || !file.exists()) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }
        try {
            MediaPlayer player = new MediaPlayer(new Media(file.toURI().toString()));
            activeVoicePlayers.add(player);
            Runnable finish = () -> {
                try {
                    player.stop();
                    player.dispose();
                } catch (Throwable ignored) {
                    // 静默跳过。
                }
                activeVoicePlayers.remove(player);
                if (onFinished != null) {
                    onFinished.run();
                }
            };
            player.setOnEndOfMedia(finish);
            player.setOnError(finish);
            player.play();
        } catch (Throwable ignored) {
            if (onFinished != null) {
                onFinished.run();
            }
        }
    }

    private Map<String, String> createYakuVoiceMap() {
        Map<String, String> map = new HashMap<>();
        map.put("立直", "1-yaku_riichi.mp3");
        map.put("双立直", "2-yaku_doubleriichi.mp3");
        map.put("一发", "1-yaku_ippatsu.mp3");
        map.put("门前清自摸和", "1-yaku_tsumo.mp3");
        map.put("断幺九", "1-yaku_allsimple.mp3");
        map.put("平和", "1-yaku_pinfu.mp3");
        map.put("一杯口", "1-yaku_Iipeikou.mp3");
        map.put("海底摸月", "1-yaku_haidei.mp3");
        map.put("河底捞鱼", "1-yaku_hodei.mp3");
        map.put("岭上开花", "1-yaku_rinshan.mp3");
        map.put("抢杠", "1-yaku_chankan.mp3");
        map.put("役牌 白", "1-yaku_haku.mp3");
        map.put("役牌 发", "1-yaku_hatsu.mp3");
        map.put("役牌 中", "1-yaku_chun.mp3");
        map.put("三色同顺", "2-yaku_sanshoku_donjun.mp3");
        map.put("一气通贯", "2-yaku_ittsuu.mp3");
        map.put("混全带幺九", "2-yaku_chantai.mp3");
        map.put("对对和", "2-yaku_toitoi.mp3");
        map.put("三暗刻", "2-yaku_sanankou.mp3");
        map.put("三杠子", "2-sankang.mp3");
        map.put("三色同刻", "2-yaku_sanshoku_doukou.mp3");
        map.put("七对子", "2-yaku_sevenpair.mp3");
        map.put("混老头", "2-yaku_honroutou.mp3");
        map.put("小三元", "2-yaku_shousangen.mp3");
        map.put("混一色", "3-yaku_honitsu.mp3");
        map.put("纯全带幺九", "3-yaku_junchan.mp3");
        map.put("二杯口", "3-yaku_ryanpeikou.mp3");
        map.put("清一色", "6-yaku_chinitsu.mp3");
        map.put("流局满贯", "5-yaku_nagashimangan.mp3");
        map.put("天和", "13-tianhu.mp3");
        map.put("地和", "13-dihu.mp3");
        map.put("大三元", "13-dasanyuan.mp3");
        map.put("四暗刻", "13-sianke.mp3");
        map.put("四暗刻单骑", "26-siankedanqi.mp3");
        map.put("字一色", "13-ziyise.mp3");
        map.put("绿一色", "13-lvyise.mp3");
        map.put("清老头", "13-qinglaotou.mp3");
        map.put("国士无双", "13-guoshiwushuang.mp3");
        map.put("国士无双十三面", "26-guoshiwushuangshisanmian.mp3");
        map.put("小四喜", "13-xiaosixi.mp3");
        map.put("四杠子", "13-sigangzi.mp3");
        map.put("九莲宝灯", "13-jiulianbaodeng.mp3");
        map.put("纯正九莲宝灯", "26-chunzhengjiulianbaodeng.mp3");
        map.put("大四喜", "26-dasixi.mp3");
        return map;
    }

    private String resolveYakuVoiceFileName(ScoringItem item, Wind seatWind, Wind prevailingWind, List<ScoringItem> allItems) {
        String displayName = item.getDisplayName();
        if ("役牌 门风牌".equals(displayName)) {
            return resolveWindVoiceFileName(seatWind);
        }
        if ("役牌 场风牌".equals(displayName)) {
            if (seatWind == prevailingWind && containsScoringItem(allItems, "役牌 门风牌")) {
                return resolveDoubleWindVoiceFileName(prevailingWind);
            }
            return resolveWindVoiceFileName(prevailingWind);
        }
        return yakuVoiceMap.get(displayName);
    }

    private boolean containsScoringItem(List<ScoringItem> items, String displayName) {
        if (items == null || displayName == null) {
            return false;
        }
        for (ScoringItem item : items) {
            if (item != null && displayName.equals(item.getDisplayName())) {
                return true;
            }
        }
        return false;
    }

    private String resolveWindVoiceFileName(Wind wind) {
        if (wind == null) {
            return null;
        }
        return switch (wind) {
            case EAST -> "1-yaku_east.mp3";
            case SOUTH -> "1-yaku_south.mp3";
            case WEST -> "1-yaku_west.mp3";
            case NORTH -> "1-yaku_north.mp3";
        };
    }

    private String resolveDoubleWindVoiceFileName(Wind wind) {
        if (wind == null) {
            return null;
        }
        return switch (wind) {
            case EAST -> "1-yaku_double_east.mp3";
            case SOUTH -> "1-yaku_double_south.mp3";
            case WEST -> "1-yaku_double_west.mp3";
            case NORTH -> "1-yaku_double_north.mp3";
        };
    }
}
