package com.example.myquizapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    TextView totalQuestionsTextView;
    TextView questionTextView;
    TextView questionNumberTextView;
    TextView timerText;
    Button ansA, ansB, ansC, ansD;
    Button submitBtn;

    int score = 0;
    int totalQuestion = QuestionAnswer.question.length;
    int currentQuestionIndex = 0;
    String selectedAnswer = "";

    private CountDownTimer timer;
    private final long timerDuration = 10000;

    List<Integer> questionOrder; // store randomized question order

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        totalQuestionsTextView = findViewById(R.id.total_questions);
        questionTextView = findViewById(R.id.question);
        questionNumberTextView = findViewById(R.id.question_number);
        timerText = findViewById(R.id.timer_text);
        ansA = findViewById(R.id.ans_A);
        ansB = findViewById(R.id.ans_B);
        ansC = findViewById(R.id.ans_C);
        ansD = findViewById(R.id.ans_D);
        submitBtn = findViewById(R.id.submit_btn);

        ansA.setOnClickListener(this);
        ansB.setOnClickListener(this);
        ansC.setOnClickListener(this);
        ansD.setOnClickListener(this);
        submitBtn.setOnClickListener(this);

        totalQuestionsTextView.setText("Total questions: " + totalQuestion);

        generateRandomOrder(); // create random question order
        loadNewQuestion();
    }

    void generateRandomOrder() {
        questionOrder = new ArrayList<>();
        for (int i = 0; i < totalQuestion; i++) {
            questionOrder.add(i);
        }
        Collections.shuffle(questionOrder);
    }

    @Override
    public void onClick(View view) {
        Button clickedButton = (Button) view;

        if (clickedButton.getId() == R.id.submit_btn) {
            if (selectedAnswer.equals("")) {
                return;
            }

            if (timer != null) timer.cancel();

            int questionIndex = questionOrder.get(currentQuestionIndex);
            String correctAnswer = QuestionAnswer.correctAnswers[questionIndex];

            // show feedback colors
            if (ansA.getText().toString().equals(correctAnswer)) ansA.setBackgroundColor(Color.GREEN);
            else if (ansA.getText().toString().equals(selectedAnswer)) ansA.setBackgroundColor(Color.RED);

            if (ansB.getText().toString().equals(correctAnswer)) ansB.setBackgroundColor(Color.GREEN);
            else if (ansB.getText().toString().equals(selectedAnswer)) ansB.setBackgroundColor(Color.RED);

            if (ansC.getText().toString().equals(correctAnswer)) ansC.setBackgroundColor(Color.GREEN);
            else if (ansC.getText().toString().equals(selectedAnswer)) ansC.setBackgroundColor(Color.RED);

            if (ansD.getText().toString().equals(correctAnswer)) ansD.setBackgroundColor(Color.GREEN);
            else if (ansD.getText().toString().equals(selectedAnswer)) ansD.setBackgroundColor(Color.RED);

            disableButtons();

            new Handler().postDelayed(() -> {
                if (selectedAnswer.equals(correctAnswer)) {
                    score++;
                }
                currentQuestionIndex++;
                if (currentQuestionIndex < totalQuestion) {
                    enableButtons();
                    loadNewQuestion();
                } else {
                    finishQuiz();
                }
            }, 1000);

        } else {
            selectedAnswer = clickedButton.getText().toString();

            ansA.setBackgroundColor(Color.WHITE);
            ansB.setBackgroundColor(Color.WHITE);
            ansC.setBackgroundColor(Color.WHITE);
            ansD.setBackgroundColor(Color.WHITE);

            clickedButton.setBackgroundColor(ContextCompat.getColor(this, R.color.amethyst));
        }
    }

    void disableButtons() {
        ansA.setEnabled(false);
        ansB.setEnabled(false);
        ansC.setEnabled(false);
        ansD.setEnabled(false);
    }

    void enableButtons() {
        ansA.setEnabled(true);
        ansB.setEnabled(true);
        ansC.setEnabled(true);
        ansD.setEnabled(true);
    }

    void loadNewQuestion() {
        if (currentQuestionIndex == totalQuestion) {
            finishQuiz();
            return;
        }

        if (timer != null) timer.cancel();

        int questionIndex = questionOrder.get(currentQuestionIndex);
        int questionNumber = currentQuestionIndex + 1;

        questionNumberTextView.setText("Question " + questionNumber + " of " + totalQuestion);
        questionTextView.setText(QuestionAnswer.question[questionIndex]);
        timerText.setText("Time left: " + timerDuration / 1000 + "s");

        ansA.setText(QuestionAnswer.choices[questionIndex][0]);
        ansB.setText(QuestionAnswer.choices[questionIndex][1]);
        ansC.setText(QuestionAnswer.choices[questionIndex][2]);
        ansD.setText(QuestionAnswer.choices[questionIndex][3]);

        ansA.setBackgroundColor(Color.WHITE);
        ansB.setBackgroundColor(Color.WHITE);
        ansC.setBackgroundColor(Color.WHITE);
        ansD.setBackgroundColor(Color.WHITE);
        selectedAnswer = "";

        timer = new CountDownTimer(timerDuration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timerText.setText("Time left: " + millisUntilFinished / 1000 + "s");
            }

            @Override
            public void onFinish() {
                handleTimeUp();
            }
        };
        timer.start();
    }

    void handleTimeUp() {
        if (timer != null) timer.cancel();
        currentQuestionIndex++;
        if (currentQuestionIndex < totalQuestion) {
            loadNewQuestion();
        } else {
            finishQuiz();
        }
    }

    void finishQuiz() {
        if (timer != null) timer.cancel();

        String title, message;
        if (score > totalQuestion * 0.4) {
            title = "Passed";
            message = "You passed!\nScore: " + score + "/" + totalQuestion;
        } else {
            title = "Failed";
            message = "You failed.\nScore: " + score + "/" + totalQuestion;
        }

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Restart", (dialog, i) -> restartQuiz())
                .setCancelable(false)
                .show();
    }

    void restartQuiz() {
        score = 0;
        currentQuestionIndex = 0;
        generateRandomOrder(); // reshuffle on restart
        loadNewQuestion();
    }
}
