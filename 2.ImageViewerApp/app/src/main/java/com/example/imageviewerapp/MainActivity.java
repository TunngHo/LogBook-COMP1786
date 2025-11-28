package com.example.imageviewer;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.imageviewer.R;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView;
    private Button btnPrevious;
    private Button btnNext;

    private int[] images = {
            R.drawable.image1,
            R.drawable.image2,
            R.drawable.image3
    };

    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);

        displayImage();

        btnPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPreviousImage();
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showNextImage();
            }
        });

        updateButtonStates();
    }

    private void displayImage() {
        imageView.setImageResource(images[currentIndex]);
    }

    private void showPreviousImage() {
        if (currentIndex > 0) {
            currentIndex--;
            displayImage();
            updateButtonStates();
        }
    }

    private void showNextImage() {
        if (currentIndex < images.length - 1) {
            currentIndex++;
            displayImage();
            updateButtonStates();
        }
    }

    private void updateButtonStates() {
        btnPrevious.setEnabled(currentIndex > 0);

        btnNext.setEnabled(currentIndex < images.length - 1);
    }
}