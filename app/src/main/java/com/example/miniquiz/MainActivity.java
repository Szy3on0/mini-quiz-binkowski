package com.example.miniquiz;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView titleText;
    private Button startButton;
    private TextView questionText;
    private Button answerAButton, answerBButton, answerCButton;
    private TextView scoreText;
    private Button resetButton;

    private List<Question> questions;
    private List<Question> selectedQuestions;
    private int currentIndex = 0;
    private int score = 0;
    private static final int TOTAL_QUESTIONS = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // find views
        titleText = findViewById(R.id.titleText);
        startButton = findViewById(R.id.startButton);
        questionText = findViewById(R.id.questionText);
        answerAButton = findViewById(R.id.answerAButton);
        answerBButton = findViewById(R.id.answerBButton);
        answerCButton = findViewById(R.id.answerCButton);
        scoreText = findViewById(R.id.scoreText);
        resetButton = findViewById(R.id.resetButton);

        // prepare questions
        prepareQuestionBank();

        // initial state
        showInitialState();

        // start
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startQuiz();
            }
        });

        // answer listeners
        View.OnClickListener answerClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button b = (Button) v;
                handleAnswer(b.getText().toString());
            }
        };
        answerAButton.setOnClickListener(answerClick);
        answerBButton.setOnClickListener(answerClick);
        answerCButton.setOnClickListener(answerClick);

        // reset
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { resetQuiz(); }
        });
    }

    private void prepareQuestionBank() {
        questions = new ArrayList<>();
        questions.add(new Question("Stolica Włoch to:", "Rzym", "Paryż", "Madryt", "Rzym"));
        questions.add(new Question("Kolor nieba w pochmurny dzień:", "Niebieski", "Szary", "Zielony", "Szary"));
        questions.add(new Question("2 + 2 = ?", "3", "4", "5", "4"));
        questions.add(new Question("Który z nich jest ssakiem?", "Rekin", "Delfin", "Krokodyl", "Delfin"));
        questions.add(new Question("Największy kontynent to:", "Afryka", "Azja", "Europa", "Azja"));
        questions.add(new Question("Język używany w Brazylii:", "Hiszpański", "Portugalski", "Francuski", "Portugalski"));
        questions.add(new Question("Symbol chemiczny wody:", "O2", "H2O", "CO2", "H2O"));
        questions.add(new Question("Ile minut ma godzina?", "30", "60", "90", "60"));
        questions.add(new Question("Stolica Polski:", "Kraków", "Wrocław", "Warszawa", "Warszawa"));
        questions.add(new Question("Planeta, na której żyjemy:", "Mars", "Ziemia", "Wenus", "Ziemia"));
    }

    private void showInitialState() {
        // only title, start button and score visible
        questionText.setVisibility(View.GONE);
        setAnswerButtonsVisible(false);
        score = 0;
        currentIndex = 0;
        updateScoreText();
        startButton.setVisibility(View.VISIBLE);
    }

    private void startQuiz() {
        if (questions.size() < TOTAL_QUESTIONS) {
            Toast.makeText(this, "Za mało pytań w banku.", Toast.LENGTH_LONG).show();
            return;
        }
        // pick random 5
        List<Question> copy = new ArrayList<>(questions);
        Collections.shuffle(copy);
        selectedQuestions = copy.subList(0, TOTAL_QUESTIONS);

        score = 0;
        currentIndex = 0;
        updateScoreText();

        startButton.setVisibility(View.GONE);
        questionText.setVisibility(View.VISIBLE);
        setAnswerButtonsVisible(true);
        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        if (currentIndex >= selectedQuestions.size()) {
            showEndDialog();
            return;
        }
        Question q = selectedQuestions.get(currentIndex);
        questionText.setText(q.getQuestionText());
        answerAButton.setText(q.getAnswerA());
        answerBButton.setText(q.getAnswerB());
        answerCButton.setText(q.getAnswerC());
    }

    private void handleAnswer(String chosen) {
        Question current = selectedQuestions.get(currentIndex);
        if (chosen.equals(current.getCorrectAnswer())) {
            score++;
            updateScoreText();
            Toast.makeText(this, "Poprawna odpowiedź!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Błędna. Poprawna: " + current.getCorrectAnswer(), Toast.LENGTH_SHORT).show();
        }

        currentIndex++;
        if (currentIndex < selectedQuestions.size()) {
            showCurrentQuestion();
        } else {
            showEndDialog();
        }
    }

    private void showEndDialog() {
        setAnswerButtonsVisible(false);
        startButton.setVisibility(View.VISIBLE);
        String message = "Koniec quizu! Twój wynik: " + score + " / " + TOTAL_QUESTIONS;
        new AlertDialog.Builder(this)
                .setTitle("Wynik")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void resetQuiz() {
        score = 0;
        currentIndex = 0;
        selectedQuestions = null;
        updateScoreText();
        questionText.setVisibility(View.GONE);
        setAnswerButtonsVisible(false);
        startButton.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Quiz zresetowany.", Toast.LENGTH_SHORT).show();
    }

    private void updateScoreText() {
        scoreText.setText("Wynik: " + score);
    }

    private void setAnswerButtonsVisible(boolean visible) {
        int v = visible ? View.VISIBLE : View.GONE;
        answerAButton.setVisibility(v);
        answerBButton.setVisibility(v);
        answerCButton.setVisibility(v);
    }
}
