package com.example.youtubesearch.ui;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.youtubesearch.R;
import com.example.youtubesearch.databinding.ActivityMainBinding;
import com.example.youtubesearch.model.Video;

public class MainActivity extends AppCompatActivity {

    // القيم التي تُرسل للـ API (بنفس ترتيب عناصر الـ Spinner)
    private static final String[] SORT_VALUES = {"relevance", "date", "viewCount", "rating"};
    private static final String[] DURATION_VALUES = {null, "short", "medium", "long"};

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private VideoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        setupRecyclerView();
        setupSpinners();
        setupSearchInput();

        // مراقبة حالة الشاشة وتحديث الواجهة
        viewModel.getState().observe(this, this::render);
    }

    private void setupRecyclerView() {
        adapter = new VideoAdapter(this::openVideo);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void setupSpinners() {
        binding.sortSpinner.setAdapter(spinnerAdapter(R.array.sort_options));
        binding.durationSpinner.setAdapter(spinnerAdapter(R.array.duration_options));
    }

    private ArrayAdapter<CharSequence> spinnerAdapter(int arrayRes) {
        ArrayAdapter<CharSequence> a = ArrayAdapter.createFromResource(
                this, arrayRes, android.R.layout.simple_spinner_item);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private void setupSearchInput() {
        // البحث عند الضغط على الزر
        binding.searchButton.setOnClickListener(v -> performSearch());

        // البحث عند الضغط على زر Search/Enter في الكيبورد
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            boolean isEnter = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || isEnter) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = binding.searchEditText.getText().toString().trim();

        // خطأ: حقل البحث فارغ
        if (query.isEmpty()) {
            binding.searchEditText.setError(getString(R.string.error_empty_query));
            return;
        }

        hideKeyboard();
        viewModel.search(
                query,
                SORT_VALUES[binding.sortSpinner.getSelectedItemPosition()],
                DURATION_VALUES[binding.durationSpinner.getSelectedItemPosition()]
        );
    }

    // عرض الحالة المناسبة: تحميل / نتائج / لا نتائج / خطأ
    private void render(UiState state) {
        binding.searchButton.setEnabled(state.type != UiState.Type.LOADING);
        switch (state.type) {
            case IDLE:
                showMessage(getString(R.string.msg_idle));
                break;
            case LOADING:
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.recyclerView.setVisibility(View.GONE);
                binding.messageText.setVisibility(View.GONE);
                break;
            case SUCCESS:
                binding.progressBar.setVisibility(View.GONE);
                binding.messageText.setVisibility(View.GONE);
                binding.recyclerView.setVisibility(View.VISIBLE);
                adapter.submitList(state.videos, () -> binding.recyclerView.scrollToPosition(0));
                break;
            case EMPTY:
                showMessage(getString(R.string.msg_no_results, state.text));
                break;
            case ERROR:
                showMessage(state.text);
                break;
        }
    }

    private void showMessage(String text) {
        binding.progressBar.setVisibility(View.GONE);
        binding.recyclerView.setVisibility(View.GONE);
        binding.messageText.setText(text);
        binding.messageText.setVisibility(View.VISIBLE);
    }

    // فتح الفيديو في تطبيق يوتيوب أو المتصفح
    private void openVideo(Video video) {
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/watch?v=" + video.getId()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_open_video, Toast.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.getRoot().getWindowToken(), 0);
        }
    }
}
