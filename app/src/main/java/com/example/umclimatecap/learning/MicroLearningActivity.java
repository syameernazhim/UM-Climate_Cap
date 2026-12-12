package com.example.umclimatecap.learning;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.example.umclimatecap.R;

public class MicroLearningActivity extends AppCompatActivity {

    /** Optional extra: "plastic_free" or "smart_waste" opens that lesson straight away. */
    public static final String EXTRA_OPEN = "open_lesson";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_micro_learning);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new QuizListFragment())
                    .commit();

            // Opened from Home's "Continue Learning" card: go straight to that lesson
            String open = getIntent().getStringExtra(EXTRA_OPEN);
            Fragment lesson = null;
            if ("plastic_free".equals(open)) {
                lesson = new LessonDetailFragment();
            } else if ("smart_waste".equals(open)) {
                lesson = new SmartWasteLessonDetailFragment();
            }
            if (lesson != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, lesson)
                        .addToBackStack(null)
                        .commit();
            }
        }
    }
}