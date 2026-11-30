package ru.mirea.pavlovve.resultapifragmentapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import ru.mirea.pavlovve.resultapifragmentapp.R;

/**
 * Получатель данных. Подписывается на {@code requestKey} в том же
 * FragmentManager, куда DataFragment отправляет результат, и показывает
 * полученный текст в интерфейсе.
 */
public class BottomSheetFragment extends BottomSheetDialogFragment {

    private TextView resultView;
    private String receivedText;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getParentFragmentManager().setFragmentResultListener(
                DataFragment.REQUEST_KEY,
                this,
                (requestKey, bundle) -> {
                    receivedText = bundle.getString(DataFragment.KEY_MESSAGE);
                    bindReceivedText();
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        resultView = view.findViewById(R.id.textResult);
        ((TextView) view.findViewById(R.id.textRequestKey))
                .setText(getString(R.string.request_key_value, DataFragment.REQUEST_KEY));
        view.findViewById(R.id.buttonClose).setOnClickListener(v -> dismiss());
        bindReceivedText();
    }

    private void bindReceivedText() {
        if (resultView == null) {
            return;
        }
        if (receivedText == null || receivedText.isEmpty()) {
            resultView.setText(R.string.bottom_sheet_empty);
        } else {
            resultView.setText(receivedText);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        resultView = null;
    }
}
