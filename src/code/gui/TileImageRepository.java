package gui;

import config.*;
import debug.*;
import model.*;
import tile.*;
import win.*;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 负责加载麻将牌图片资源。
 */
public class TileImageRepository {
    private static final String TILE_IMAGE_DIR = "src/images/tiles";
    private static final String VECTOR_SVG_DIR = "src/images/Vectors 矢量图/SVG";
    private static final String VECTOR_TRANSPARENT_SVG_DIR = "src/images/Vectors 矢量图/SVG(透明背景 Transparent background)";
    private static final String AVATAR_IMAGE_DIR = "src/images/avatar";
    private static final String TILE_SPRITE_NAME = "mjui.png";
    private static final String BACK_TILE_NAME = "b.png";
    private static final String RIICHI_STICK_NAME = "RiiChi.png";
    private static final String RIGHT_HAND_TILE_NAME = "tile-1.png";
    private static final String TOP_HAND_TILE_NAME = "tile-2.png";
    private static final String LEFT_HAND_TILE_NAME = "tile-3.png";
    private static final int SPRITE_COLS = 10;
    private static final int SPRITE_ROWS = 4;

    private final Map<String, Image> cache = new HashMap<>();
    private final Image fallbackImage;
    private final Image tileSpriteSheet;

    /**
     * 创建图片资源仓库。
     */
    public TileImageRepository() {
        this.tileSpriteSheet = loadRasterImage(TILE_IMAGE_DIR, "tile-sprite:" + TILE_SPRITE_NAME, TILE_SPRITE_NAME);
        this.fallbackImage = loadRasterImage(TILE_IMAGE_DIR, "tile-back:" + BACK_TILE_NAME, BACK_TILE_NAME);
    }

    /**
     * 获取指定牌值对应的图片。
     *
     * @param tile 牌值
     * @return 牌面图片
     */
    public Image getTileImage(int tile) {
        Image spriteTile = loadTileFromSprite(tile);
        if (spriteTile != null) {
            return spriteTile;
        }

        String baseName = toBaseName(tile);
        return loadTileImage(baseName);
    }

    /**
     * 获取牌背图片。
     *
     * @return 牌背图片
     */
    public Image getBackImage() {
        return fallbackImage;
    }

    public Image getRightHandBackImage() {
        return loadRasterImage(TILE_IMAGE_DIR, "tile-right-hand:" + RIGHT_HAND_TILE_NAME, RIGHT_HAND_TILE_NAME);
    }

    public Image getTopHandBackImage() {
        return loadRasterImage(TILE_IMAGE_DIR, "tile-top-hand:" + TOP_HAND_TILE_NAME, TOP_HAND_TILE_NAME);
    }

    public Image getLeftHandBackImage() {
        return loadRasterImage(TILE_IMAGE_DIR, "tile-left-hand:" + LEFT_HAND_TILE_NAME, LEFT_HAND_TILE_NAME);
    }

    /**
     * 获取立直棒图片。
     *
     * @return 立直棒图片
     */
    public Image getRiichiStickImage() {
        return loadRasterImage(TILE_IMAGE_DIR, "tile-riichi-stick:" + RIICHI_STICK_NAME, RIICHI_STICK_NAME);
    }

    /**
     * 随机获取指定数量的头像图片。
     *
     * @param count 需要的头像数量
     * @return 随机头像列表
     */
    public List<Image> getRandomAvatarImages(int count) {
        if (count <= 0) {
            return List.of();
        }

        List<String> avatarFileNames = listAvatarFileNames();
        if (avatarFileNames.isEmpty()) {
            return List.of();
        }

        Collections.shuffle(avatarFileNames);
        List<Image> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String fileName = avatarFileNames.get(i % avatarFileNames.size());
            result.add(loadAvatarImage(fileName));
        }
        return result;
    }

    /**
     * 将牌值映射为资源基础文件名。
     *
     * @param tile 牌值
     * @return 对应的基础名
     */
    private String toBaseName(int tile) {
        if (tile >= 1 && tile <= 9) {
            return tile + "m";
        }
        if (tile >= 11 && tile <= 19) {
            return (tile - 10) + "p";
        }
        if (tile >= 21 && tile <= 29) {
            return (tile - 20) + "s";
        }
        if (tile == TileCatalog.RED_FIVE_MAN) {
            return "0m";
        }
        if (tile == TileCatalog.RED_FIVE_PIN) {
            return "0p";
        }
        if (tile == TileCatalog.RED_FIVE_SOU) {
            return "0s";
        }
        if (tile >= 31 && tile <= 37) {
            return (tile - 30) + "z";
        }
        return "back";
    }

    /**
     * 从资源目录加载牌图。
     *
     * @param baseName 资源基础名
     * @return 图片对象
     */
    private Image loadTileImage(String baseName) {
        String cacheKey = "tile:" + baseName;
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        Path resolvedPath = resolveTileAssetPath(baseName);
        Image image = resolvedPath == null ? fallbackImage : loadImageFromPath(cacheKey, resolvedPath);
        cache.put(cacheKey, image);
        return image;
    }

    /**
     * 从整张麻将图集切出指定牌面。
     *
     * @param tile 牌值
     * @return 切出的牌图；若图集不可用或没有映射则返回 null
     */
    private Image loadTileFromSprite(int tile) {
        if (tileSpriteSheet == null) {
            return null;
        }

        SpriteCell cell = resolveSpriteCell(tile);
        if (cell == null) {
            return null;
        }

        String cacheKey = "tile-sprite:" + tile;
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        PixelReader reader = tileSpriteSheet.getPixelReader();
        if (reader == null) {
            return null;
        }

        int cellWidth = (int) Math.round(tileSpriteSheet.getWidth() / SPRITE_COLS);
        int cellHeight = (int) Math.round(tileSpriteSheet.getHeight() / SPRITE_ROWS);
        WritableImage image = new WritableImage(
                reader,
                cell.col * cellWidth,
                cell.row * cellHeight,
                cellWidth,
                cellHeight
        );
        cache.put(cacheKey, image);
        return image;
    }

    /**
     * 加载头像图片。
     *
     * @param fileName 文件名
     * @return 图片对象
     */
    private Image loadAvatarImage(String fileName) {
        return loadRasterImage(AVATAR_IMAGE_DIR, "avatar:" + fileName, fileName);
    }

    /**
     * 从指定目录加载位图并缓存。
     *
     * @param directory 目录
     * @param cacheKey 缓存键
     * @param fileName 文件名
     * @return 图片对象
     */
    private Image loadRasterImage(String directory, String cacheKey, String fileName) {
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        Path imagePath = Paths.get(directory, fileName);
        Image image = Files.exists(imagePath) ? loadImageFromPath(cacheKey, imagePath) : fallbackImage;
        cache.put(cacheKey, image);
        return image;
    }

    /**
     * 按当前资源布局解析牌图路径。
     *
     * @param baseName 资源基础名
     * @return 命中的资源路径；若不存在则返回 null
     */
    private Path resolveTileAssetPath(String baseName) {
        List<Path> candidates = List.of(
                Paths.get(TILE_IMAGE_DIR, baseName + ".png"),
                Paths.get(TILE_IMAGE_DIR, baseName + ".svg"),
                Paths.get(VECTOR_TRANSPARENT_SVG_DIR, baseName + ".svg"),
                Paths.get(VECTOR_SVG_DIR, baseName + ".svg")
        );

        for (Path candidate : candidates) {
            if (Files.exists(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * 从绝对路径加载图片。
     *
     * @param cacheKey 缓存键
     * @param imagePath 文件路径
     * @return 图片对象
     */
    private Image loadImageFromPath(String cacheKey, Path imagePath) {
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }
        return new Image(imagePath.toUri().toString());
    }

    /**
     * 枚举头像文件名。
     *
     * @return 头像文件名列表
     */
    private List<String> listAvatarFileNames() {
        Path avatarDir = Paths.get(AVATAR_IMAGE_DIR);
        if (!Files.isDirectory(avatarDir)) {
            return List.of();
        }

        try (Stream<Path> stream = Files.list(avatarDir)) {
            List<String> fileNames = new ArrayList<>();
            for (Path path : (Iterable<Path>) stream::iterator) {
                if (Files.isRegularFile(path)) {
                    fileNames.add(path.getFileName().toString());
                }
            }
            return fileNames;
        } catch (IOException exception) {
            return List.of();
        }
    }

    /**
     * 将牌值映射到图集中的格子位置。
     *
     * @param tile 牌值
     * @return 图集格子；若无映射则返回 null
     */
    private SpriteCell resolveSpriteCell(int tile) {
        return switch (tile) {
            case 21 -> new SpriteCell(0, 0);
            case 22 -> new SpriteCell(1, 0);
            case 23 -> new SpriteCell(2, 0);
            case 24 -> new SpriteCell(3, 0);
            case 25 -> new SpriteCell(4, 0);
            case 26 -> new SpriteCell(5, 0);
            case 27 -> new SpriteCell(6, 0);
            case 28 -> new SpriteCell(7, 0);
            case 29 -> new SpriteCell(8, 0);
            case TileCatalog.RED_FIVE_SOU -> new SpriteCell(9, 0);

            case 1 -> new SpriteCell(0, 1);
            case 2 -> new SpriteCell(1, 1);
            case 3 -> new SpriteCell(2, 1);
            case 4 -> new SpriteCell(3, 1);
            case 5 -> new SpriteCell(4, 1);
            case 6 -> new SpriteCell(5, 1);
            case 7 -> new SpriteCell(6, 1);
            case 8 -> new SpriteCell(7, 1);
            case 9 -> new SpriteCell(8, 1);
            case TileCatalog.RED_FIVE_MAN -> new SpriteCell(9, 1);

            case 11 -> new SpriteCell(0, 2);
            case 12 -> new SpriteCell(1, 2);
            case 13 -> new SpriteCell(2, 2);
            case 14 -> new SpriteCell(3, 2);
            case 15 -> new SpriteCell(4, 2);
            case 16 -> new SpriteCell(5, 2);
            case 17 -> new SpriteCell(6, 2);
            case 18 -> new SpriteCell(7, 2);
            case 19 -> new SpriteCell(8, 2);
            case TileCatalog.RED_FIVE_PIN -> new SpriteCell(9, 2);

            case 31 -> new SpriteCell(0, 3);
            case 32 -> new SpriteCell(1, 3);
            case 33 -> new SpriteCell(2, 3);
            case 34 -> new SpriteCell(3, 3);
            case 35 -> new SpriteCell(4, 3);
            case 36 -> new SpriteCell(5, 3);
            case 37 -> new SpriteCell(6, 3);
            default -> null;
        };
    }

    /**
     * 表示图集中的格子坐标。
     */
    private static final class SpriteCell {
        private final int col;
        private final int row;

        private SpriteCell(int col, int row) {
            this.col = col;
            this.row = row;
        }
    }
}
