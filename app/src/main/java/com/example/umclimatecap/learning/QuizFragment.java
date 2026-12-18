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
import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.GamificationUi;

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

    private String[] questions;
    private String[][] answers;
    private int[] correctAnswers;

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

        if ("smart_waste".equals(quizId)) {

            loadSmartWasteQuiz();
            tvQuizTitle.setText("Smart Waste Management Quiz");

        } else if ("renewable_energy".equals(quizId)) {

            loadRenewableEnergyQuiz();
            tvQuizTitle.setText("Renewable Energy Quiz");

        } else {

            loadPlasticFreeQuiz();
            tvQuizTitle.setText("Plastic-Free Campus Quiz");
        }

        quizProgress.setMax(questions.length);

        btnNext.setOnClickListener(v -> nextQuestion());
        btnFinish.setOnClickListener(v -> finishQuiz());

        showQuestion();
    }

    private void loadPlasticFreeQuiz() {

        questions = new String[]{
                "What is one effective way to reduce plastic waste on campus?",
                "Which item is an example of single-use plastic?",
                "Why is plastic pollution harmful to marine life?",
                "Which action supports a plastic-free campus?",
                "What should students do when they see recyclable plastic waste?"
        };

        answers = new String[][]{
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

        correctAnswers = new int[]{1, 2, 2, 0, 3};
    }

    private void loadSmartWasteQuiz() {

        questions = new String[]{
                "Which of the following is commonly recyclable?",
                "What does the 3R principle stand for?",
                "What should you do before recycling a food container?",
                "How should you separate your waste on campus?",
                "Where should used batteries be disposed of?"
        };

        answers = new String[][]{
                {
                        "Clean paper and cardboard",
                        "Used tissues",
                        "Food leftovers",
                        "Greasy food waste"
                },
                {
                        "Remove, Return, Replace",
                        "Reduce, Reuse, Recycle",
                        "Reuse, Remove, Repair",
                        "Recycle, Reject, Replace"
                },
                {
                        "Throw it away with food inside",
                        "Mix it with general waste",
                        "Empty and rinse it when required",
                        "Leave leftover food inside"
                },
                {
                        "Put all waste into one bin",
                        "Choose a bin randomly",
                        "Leave waste beside the bin",
                        "Follow the labels on the waste bins"
                },
                {
                        "Into any recycling bin",
                        "Into a drain",
                        "At a designated battery collection point",
                        "Into food waste"
                }
        };

        correctAnswers = new int[]{0, 1, 2, 3, 2};
    }

    private void loadRenewableEnergyQuiz() {

        questions = new String[]{
                "Which of the following is a renewable energy source?",
                "How does solar energy generate electricity?",
                "Which renewable energy source uses moving air?",
                "Why is renewable energy better for the environment?",
                "Which action helps conserve energy on campus?"
        };

        answers = new String[][]{
                {
                        "Coal",
                        "Natural gas",
                        "Solar energy",
                        "Petroleum"
                },
                {
                        "By burning plastic",
                        "By converting sunlight into electricity",
                        "By using coal",
                        "By burning petrol"
                },
                {
                        "Hydropower",
                        "Biomass",
                        "Wind energy",
                        "Natural gas"
                },
                {
                        "It produces more air pollution",
                        "It reduces reliance on fossil fuels",
                        "It increases carbon emissions",
                        "It uses more non-renewable resources"
                },
                {
                        "Leaving lights switched on",
                        "Keeping air conditioning running unnecessarily",
                        "Switching off lights and electrical appliances when not in use",
                        "Leaving computers running overnight"
                }
        };

        correctAnswers = new int[]{2, 1, 2, 1, 2};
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

        checkAnswer(selectedId);

        quizCompleted = true;
        btnFinish.setEnabled(false);

        String quizId = requireArguments().getString(ARG_QUIZ_ID);

        int pointsEarned = calculatePoints(score);

        DatabaseHelper databaseHelper =
                DatabaseHelper.getInstance(requireContext());

        boolean scoreSaved =
                databaseHelper.saveQuizScore(quizId, score);

        boolean pointsAdded = false;

        if (scoreSaved && pointsEarned > 0) {
            pointsAdded = databaseHelper.addPoints(pointsEarned);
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

        // Module 3: quiz streak, perfect-score count and badges
        if (scoreSaved) {
            GamificationUi.showOutcome(requireContext(),
                    GamificationManager.onQuizCompleted(requireContext(), score, questions.length));
        }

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
