package ru.mirea.pavlovve.cybersporttracker.data.source;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.components.containers.Embedding;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.imageembedder.ImageEmbedder;
import com.google.mediapipe.tasks.vision.imageembedder.ImageEmbedderResult;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoMatch;
import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoRecognitionResult;

/**
 * Распознавание логотипов киберспортивных команд с помощью предобученной
 * TensorFlow Lite модели MobileNetV3-Small (MediaPipe ImageEmbedder).
 *
 * <p>Модель возвращает L2-нормированный вектор признаков размерности 1024.
 * Для каждого эталонного логотипа из assets/logo_refs вычисляется несколько
 * эмбеддингов (исходное изображение, изменение яркости, поворот и размытие),
 * а входное изображение сравнивается с ними по косинусному сходству.
 * Это позволяет распознавать логотипы без дообучения модели.</p>
 */
public class TfliteLogoDataSource {

    private static final String TAG = "TfliteLogoDataSource";
    private static final String MODEL_ASSET = "mobilenet_v3_small.tflite";
    private static final String REFERENCES_DIR = "logo_refs";
    private static final String MANIFEST_ASSET = REFERENCES_DIR + "/manifest.json";
    private static final String MODEL_DISPLAY_NAME =
            "MobileNetV3-Small / MediaPipe ImageEmbedder";
    private static final float RECOGNITION_THRESHOLD = 0.88f;
    private static final int MAX_DECODE_SIZE = 1024;
    private static final float CROP_FRACTION = 0.72f;

    private final Context context;
    private final Object lock = new Object();

    private ImageEmbedder embedder;
    private List<Reference> references;
    private boolean initialized;
    private String initializationError;

    public TfliteLogoDataSource(Context context) {
        this.context = context.getApplicationContext();
    }

    public String getModelName() {
        return MODEL_DISPLAY_NAME;
    }

    public LogoRecognitionResult recognize(String imageUri) {
        if (!ensureInitialized()) {
            return LogoRecognitionResult.error(MODEL_DISPLAY_NAME, initializationError);
        }

        Bitmap bitmap = null;
        try {
            bitmap = decodeBitmap(Uri.parse(imageUri));
            if (bitmap == null) {
                return LogoRecognitionResult.error(
                        MODEL_DISPLAY_NAME, "Не удалось открыть изображение");
            }

            long start = System.currentTimeMillis();
            Bitmap prepared = prepareForModel(bitmap);
            Embedding query = embed(prepared);
            prepared.recycle();
            if (query == null) {
                return LogoRecognitionResult.error(
                        MODEL_DISPLAY_NAME, "Модель не вернула вектор признаков");
            }

            List<LogoMatch> matches = rank(query);
            long elapsed = System.currentTimeMillis() - start;
            if (matches.isEmpty()) {
                return LogoRecognitionResult.error(
                        MODEL_DISPLAY_NAME, "Справочник логотипов пуст");
            }

            LogoMatch best = matches.get(0);
            if (best.getSimilarity() >= RECOGNITION_THRESHOLD) {
                return LogoRecognitionResult.success(
                        best.getTeamName(), best.getSimilarity(), MODEL_DISPLAY_NAME,
                        elapsed, matches);
            }
            return LogoRecognitionResult.unknown(MODEL_DISPLAY_NAME, elapsed, matches);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка распознавания логотипа", e);
            return LogoRecognitionResult.error(MODEL_DISPLAY_NAME,
                    "Ошибка распознавания: " + e.getMessage());
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
    }

    private List<LogoMatch> rank(Embedding query) {
        // Один и тот же тег может встречаться несколько раз (официальный и
        // демонстрационный логотип), поэтому оставляем лучший результат на тег.
        Map<String, Double> bestByTeam = new LinkedHashMap<>();
        Map<String, String> nameByTag = new LinkedHashMap<>();
        for (Reference reference : references) {
            double similarity = ImageEmbedder.cosineSimilarity(query, reference.embedding);
            Double previous = bestByTeam.get(reference.tag);
            if (previous == null || similarity > previous) {
                bestByTeam.put(reference.tag, similarity);
            }
            if (reference.team != null && !reference.team.isEmpty()) {
                nameByTag.put(reference.tag, reference.team);
            } else {
                nameByTag.putIfAbsent(reference.tag, reference.tag);
            }
        }

        List<LogoMatch> matches = new ArrayList<>();
        for (Map.Entry<String, Double> entry : bestByTeam.entrySet()) {
            String name = nameByTag.get(entry.getKey());
            matches.add(new LogoMatch(name == null ? entry.getKey() : name,
                    entry.getValue()));
        }
        matches.sort(Comparator.comparingDouble(LogoMatch::getSimilarity).reversed());
        if (matches.size() > 5) {
            return new ArrayList<>(matches.subList(0, 5));
        }
        return matches;
    }

    private boolean ensureInitialized() {
        synchronized (lock) {
            if (initialized) {
                return initializationError == null;
            }
            try {
                BaseOptions baseOptions = BaseOptions.builder()
                        .setModelAssetPath(MODEL_ASSET)
                        .build();
                ImageEmbedder.ImageEmbedderOptions options =
                        ImageEmbedder.ImageEmbedderOptions.builder()
                                .setBaseOptions(baseOptions)
                                .setRunningMode(RunningMode.IMAGE)
                                .setL2Normalize(true)
                                .setQuantize(false)
                                .build();
                embedder = ImageEmbedder.createFromOptions(context, options);
                references = loadReferences();
                if (references.isEmpty()) {
                    initializationError = "Не найдены эталонные логотипы";
                }
            } catch (Exception e) {
                Log.e(TAG, "Не удалось инициализировать TFLite-модель", e);
                initializationError = "Не удалось загрузить модель: " + e.getMessage();
            } finally {
                initialized = true;
            }
            return initializationError == null;
        }
    }

    private List<Reference> loadReferences() throws IOException {
        AssetManager assets = context.getAssets();
        List<Reference> result = new ArrayList<>();
        String json = readAsset(assets, MANIFEST_ASSET);
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray array = root.getAsJsonArray("references");
        if (array == null) {
            return result;
        }

        int skipped = 0;
        for (JsonElement element : array) {
            JsonObject item = element.getAsJsonObject();
            String file = stringValue(item, "file");
            String tag = stringValue(item, "tag");
            String team = stringValue(item, "team");
            if (file.isEmpty() || tag.isEmpty()) {
                continue;
            }
            String assetPath = REFERENCES_DIR + "/" + file;
            Bitmap source = null;
            try (InputStream in = assets.open(assetPath)) {
                source = BitmapFactory.decodeStream(in);
                if (source == null) {
                    skipped++;
                    continue;
                }
                for (Bitmap variant : buildReferenceVariants(source)) {
                    Embedding embedding = embed(variant);
                    if (embedding != null) {
                        result.add(new Reference(tag, team, embedding));
                    }
                    variant.recycle();
                }
            } finally {
                if (source != null) {
                    source.recycle();
                }
            }
        }
        Log.i(TAG, "Загружено эталонных эмбеддингов: " + result.size()
                + ", пропущено файлов: " + skipped);
        return result;
    }

    private List<Bitmap> buildReferenceVariants(Bitmap source) {
        Bitmap base = prepareForModel(source);
        List<Bitmap> variants = new ArrayList<>();
        variants.add(base);
        variants.add(scaleBrightness(base, 0.8f));
        variants.add(scaleBrightness(base, 1.2f));
        variants.add(rotate(base, 5f));
        variants.add(rotate(base, -5f));
        variants.add(blur(base));
        return variants;
    }

    private Bitmap prepareForModel(Bitmap source) {
        Bitmap flattened = flattenOnDark(source);
        Bitmap cropped = centerCrop(flattened, CROP_FRACTION);
        if (cropped != flattened) {
            flattened.recycle();
        }
        return cropped;
    }

    /** Прозрачный фон заменяется тёмным, чтобы белые логотипы не пропадали. */
    private Bitmap flattenOnDark(Bitmap source) {
        Bitmap result = Bitmap.createBitmap(
                source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        canvas.drawColor(Color.rgb(13, 17, 23));
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(source, 0f, 0f, paint);
        return result;
    }

    private Bitmap centerCrop(Bitmap source, float fraction) {
        int width = Math.round(source.getWidth() * fraction);
        int height = Math.round(source.getHeight() * fraction);
        if (width < 8 || height < 8 || width == source.getWidth()) {
            return source;
        }
        int left = (source.getWidth() - width) / 2;
        int top = (source.getHeight() - height) / 2;
        return Bitmap.createBitmap(source, left, top, width, height);
    }

    private Bitmap scaleBrightness(Bitmap source, float factor) {
        Bitmap result = Bitmap.createBitmap(
                source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(
                new float[]{
                        factor, 0, 0, 0, 0,
                        0, factor, 0, 0, 0,
                        0, 0, factor, 0, 0,
                        0, 0, 0, 1, 0
                }));
        canvas.drawBitmap(source, 0f, 0f, paint);
        return result;
    }

    private Bitmap rotate(Bitmap source, float degrees) {
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(),
                matrix, true);
    }

    private Bitmap blur(Bitmap source) {
        Bitmap result = Bitmap.createBitmap(
                source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setMaskFilter(new android.graphics.BlurMaskFilter(
                1.2f, android.graphics.BlurMaskFilter.Blur.NORMAL));
        canvas.drawBitmap(source, 0f, 0f, paint);
        return result;
    }

    private Embedding embed(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || embedder == null) {
            return null;
        }
        MPImage image = new BitmapImageBuilder(bitmap).build();
        ImageEmbedderResult result = embedder.embed(image);
        if (result.embeddingResult().embeddings().isEmpty()) {
            return null;
        }
        return result.embeddingResult().embeddings().get(0);
    }

    private Bitmap decodeBitmap(Uri uri) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.Source source =
                    ImageDecoder.createSource(context.getContentResolver(), uri);
            return ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                int width = info.getSize().getWidth();
                int height = info.getSize().getHeight();
                int max = Math.max(width, height);
                if (max > MAX_DECODE_SIZE) {
                    float scale = (float) MAX_DECODE_SIZE / max;
                    decoder.setTargetSize(
                            Math.max(1, Math.round(width * scale)),
                            Math.max(1, Math.round(height * scale)));
                }
            });
        }
        return decodeBitmapLegacy(uri);
    }

    private Bitmap decodeBitmapLegacy(Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        int sample = 1;
        int max = Math.max(bounds.outWidth, bounds.outHeight);
        while (max / sample > MAX_DECODE_SIZE) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            return BitmapFactory.decodeStream(in, null, options);
        }
    }

    private String readAsset(AssetManager assets, String path) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                assets.open(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private String stringValue(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? "" : element.getAsString();
    }

    /** Освобождает нативные ресурсы MediaPipe. */
    public void close() {
        synchronized (lock) {
            if (embedder != null) {
                embedder.close();
                embedder = null;
            }
            references = Collections.emptyList();
            initialized = false;
        }
    }

    private static final class Reference {
        final String tag;
        final String team;
        final Embedding embedding;

        Reference(String tag, String team, Embedding embedding) {
            this.tag = tag;
            this.team = team;
            this.embedding = embedding;
        }
    }
}
