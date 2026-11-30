package ru.mirea.pavlovve.resultapifragmentapp.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ru.mirea.pavlovve.resultapifragmentapp.R;

/**
 * Отправитель данных.
 *
 * <p>Результат пишется в {@code childFragmentManager}: именно в этом менеджере
 * зарегистрирован слушатель BottomSheetFragment. Если результат установлен
 * раньше, чем слушатель подключился, FragmentManager сохранит Bundle
 * и доставит его при подписке.</p>
 */
public class DataFragment extends Fragment {

    public static final String REQUEST_KEY = "requestKey";
    public static final String KEY_MESSAGE = "key_message";

    private static final String TAG_SHEET = "bottom_sheet";

    private TextInputEditText inputView;
    private TextInputLayout inputLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_data, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        inputView = view.findViewById(R.id.editResult);
        inputLayout = view.findViewById(R.id.inputLayout);
        view.findViewById(R.id.buttonSend).setOnClickListener(v -> sendResult());
    }

    private void sendResult() {
        String text = inputView.getText() == null ? "" : inputView.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            inputLayout.setError(getString(R.string.input_hint));
            return;
        }
        inputLayout.setError(null);

        Bundle result = new Bundle();
        result.putString(KEY_MESSAGE, text);
        getChildFragmentManager().setFragmentResult(REQUEST_KEY, result);

        if (getChildFragmentManager().findFragmentByTag(TAG_SHEET) == null) {
            new BottomSheetFragment().show(getChildFragmentManager(), TAG_SHEET);
        }
    }
}
