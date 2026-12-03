package com.example.umclimatecap.learning;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.umclimatecap.R;
import com.example.umclimatecap.data.DatabaseHelper;

public class QuizFragment extends Fragment {

    private static final String ARG_QUIZ_ID = "quiz_id";

    private TextView tvQuizTitle;
    private TextView tvQuestionNumber;
    private TextView tvQuestion;

    private ProgressBar quizProgress;
    private RadioGroup rgAnswers;

    private RadioButton[] options;

    private Button btnNext;
    private Button btnFinish;

    private int currentQuestion = 0;
    private int score = 0;

    private boolean quizCompleted = false;

    private final String[] questions = {
            "What is one effective way to reduce plastic waste on campus?",
            "Which item is an example of single-use plastic?",
            "Why is plastic pollution harmful to marine life?",
            "Which action supports a plastic-free campus?",
            "What should students do when they see recyclable plastic waste?"
    };

    private final String[][] answers = {
            {
                    "Use disposable plastic bottles",
                    "Bring a reusable water bottle",
                    "Use more plastic packaging",
                    "Throw plastic waste anywhere"
            },
            {
                    "Reusable metal bottle",
                    "Cloth shopping bag",
                    "Disposable plastic straw",
                    "Reusable food container"
            },
            {
                    "It provides food for marine animals",
                    "It makes ocean water cleaner",
                    "Marine animals may mistake plastic for food",
                    "It helps marine animals grow"
            },
            {
                    "Use reusable food containers",
                    "Buy more bottled drinks",
                    "Use plastic bags every day",
                    "Ignore plastic waste"
            },
            {
                    "Leave it on the ground",
                    "Burn it openly",
                    "Throw it into drains",
                    "Place it in the appropriate recycling bin"
            }
    };

    private final int[] correctAnswers = {1, 2, 2, 0, 3};

    public QuizFragment() {
        super(R.layout.fragment_quiz);
    }

    public static QuizFragment newInstance(String quizId) {

        QuizFragment fragment = new QuizFragment();

        Bundle args = new Bundle();
        args.putString(ARG_QUIZ_ID, quizId);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        tvQuizTitle = view.findViewById(R.id.tvQuizTitle);
        tvQuestionNumber = view.findViewById(R.id.tvQuestionNumber);
        tvQuestion = view.findViewById(R.id.tvQuestion);

        quizProgress = view.findViewById(R.id.quizProgress);
        rgAnswers = view.findViewById(R.id.rgAnswers);

        options = new RadioButton[]{
                view.findViewById(R.id.rbOption1),
                view.findViewById(R.id.rbOption2),
                view.findViewById(R.id.rbOption3),
                view.findViewById(R.id.rbOption4)
        };

        btnNext = view.findViewById(R.id.btnNext);
        btnFinish = view.findViewById(R.id.btnFinish);

        String quizId = requireArguments().getString(ARG_QUIZ_ID);

        tvQuizTitle.setText("Quiz: " + quizId);

        btnNext.setOnClickListener(v -> nextQuestion());
        btnFinish.setOnClickListener(v -> finishQuiz());

        showQuestion();
    }

    private void showQuestion() {

        tvQuestionNumber.setText(
                "Question " + (currentQuestion + 1) +
                        " of " + questions.length
        );

        quizProgress.setProgress(currentQuestion + 1);

        tvQuestion.setText(questions[currentQuestion]);

        rgAnswers.clearCheck();

        for (int i = 0; i < options.length; i++) {
            options[i].setText(answers[currentQuestion][i]);
        }

        if (currentQuestion == questions.length - 1) {

            btnNext.setVisibility(View.GONE);
            btnFinish.setVisibility(View.VISIBLE);

        } else {

            btnNext.setVisibility(View.VISIBLE);
            btnFinish.setVisibility(View.GONE);
        }
    }

    private void nextQuestion() {

        int selectedId = rgAnswers.getCheckedRadioButtonId();

        if (selectedId == -1) {

            Toast.makeText(
                    requireContext(),
                    "Please select an answer first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        checkAnswer(selectedId);

        currentQuestion++;

        showQuestion();
    }

    private void checkAnswer(int selectedId) {

        int selectedAnswer = -1;

        for (int i = 0; i < options.length; i++) {

            if (options[i].getId() == selectedId) {

                selectedAnswer = i;
                break;
            }
        }

        if (selectedAnswer == correctAnswers[currentQuestion]) {
            score++;
        }
    }

    private int calculatePoints(int finalScore) {

        if (finalScore >= 5) {
            return 15;
        } else if (finalScore == 4) {
            return 10;
        } else if (finalScore >= 2) {
            return 5;
        } else {
            return 0;
        }
    }

    private void finishQuiz() {

        if (quizCompleted) {
            return;
        }

        int selectedId = rgAnswers.getCheckedRadioButtonId();

        if (selectedId == -1) {

            Toast.makeText(
                    requireContext(),
                    "Please select an answer first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Check the final question
        checkAnswer(selectedId);

        // Prevent repeated submission
        quizCompleted = true;
        btnFinish.setEnabled(false);

        String quizId = requireArguments().getString(ARG_QUIZ_ID);

        int pointsEarned = calculatePoints(score);

        // Connect to SQLite database
        DatabaseHelper databaseHelper =
                DatabaseHelper.getInstance(requireContext());

        // Save quiz score first
        boolean scoreSaved =
                databaseHelper.saveQuizScore(quizId, score);

        boolean pointsAdded = false;

        // Award points only if the score was saved successfully
        if (scoreSaved && pointsEarned > 0) {

            pointsAdded =
                    databaseHelper.addPoints(pointsEarned);

        } else if (scoreSaved) {

            pointsAdded = true;
        }

        if (!scoreSaved) {

            Toast.makeText(
                    requireContext(),
                    "Quiz completed, but score could not be saved.",
                    Toast.LENGTH_LONG
            ).show();

        } else if (!pointsAdded) {

            Toast.makeText(
                    requireContext(),
                    "Score saved, but points could not be awarded.",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    requireContext(),
                    "Quiz completed! You earned " +
                            pointsEarned + " points.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // Navigate to results screen
        getParentFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragment_container,
                        QuizResultFragment.newInstance(
                                score,
                                questions.length
                        )
                )
                .addToBackStack(null)
                .commit();
    }
}
