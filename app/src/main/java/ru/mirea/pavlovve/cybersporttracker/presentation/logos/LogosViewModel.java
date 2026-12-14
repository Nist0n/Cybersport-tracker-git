package ru.mirea.pavlovve.cybersporttracker.presentation.logos;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoRecognitionResult;
import ru.mirea.pavlovve.cybersporttracker.domain.usecase.RecognizeLogoUseCase;

public class LogosViewModel extends ViewModel {

    private static final String TAG = "LogosViewModel";

    private final RecognizeLogoUseCase recognizeLogoUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<Boolean> processing = new MutableLiveData<>(false);
    private final MutableLiveData<String> imageUri = new MutableLiveData<>();
    private final MutableLiveData<LogoRecognitionResult> result = new MutableLiveData<>();
    private final MediatorLiveData<LogosUiState> state = new MediatorLiveData<>();

    public LogosViewModel(RecognizeLogoUseCase recognizeLogoUseCase) {
        this.recognizeLogoUseCase = recognizeLogoUseCase;
        state.addSource(processing, value -> emitState());
        state.addSource(imageUri, value -> emitState());
        state.addSource(result, value -> emitState());
    }

    public LiveData<LogosUiState> getState() {
        return state;
    }

    public String getModelName() {
        return "MobileNetV3-Small (TFLite)";
    }

    public void selectImage(String uri) {
        imageUri.setValue(uri);
        result.setValue(null);
        recognize();
    }

    public void recognize() {
        String current = imageUri.getValue();
        if (current == null || current.isEmpty()) {
            return;
        }
        if (Boolean.TRUE.equals(processing.getValue())) {
            return;
        }
        processing.setValue(true);
        executor.execute(() -> {
            try {
                LogoRecognitionResult recognition = recognizeLogoUseCase.execute(current);
                result.postValue(recognition);
            } catch (RuntimeException e) {
                Log.e(TAG, "Ошибка распознавания", e);
                result.postValue(LogoRecognitionResult.error(
                        getModelName(), e.getMessage()));
            } finally {
                processing.postValue(false);
            }
        });
    }

    private void emitState() {
        state.setValue(new LogosUiState(
                Boolean.TRUE.equals(processing.getValue()),
                imageUri.getValue(),
                result.getValue()));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}
