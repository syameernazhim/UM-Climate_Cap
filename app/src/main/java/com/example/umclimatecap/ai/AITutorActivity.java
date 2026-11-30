package com.example.umclimatecap.ai;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.umclimatecap.R;

public class AITutorActivity extends AppCompatActivity {

    private EditText messageInput;
    private LinearLayout chatContainer;
    private ScrollView chatScrollView;
    private Button btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_tutor);

        messageInput = findViewById(R.id.messageInput);
        chatContainer = findViewById(R.id.chatContainer);
        chatScrollView = findViewById(R.id.chatScrollView);
        btnSend = findViewById(R.id.btnSend);

        // Display the welcome message
        addMessage("Hello! I'm your UM ClimateCap Sustainability Tutor. "
                + "Ask me anything about climate change and sustainability.", false);

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String message = messageInput.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter a message.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Display the user's message
        addMessage(message, true);

        // Clear the input field
        messageInput.setText("");

        // Temporary response until Gemini API is integrated
        addMessage("Thanks for your question! I'm preparing an AI-powered "
                + "response for you. Gemini integration will be added next.", false);
    }

    private void addMessage(String message, boolean isUser) {
        TextView messageView = new TextView(this);

        messageView.setText(message);
        messageView.setTextSize(15);
        messageView.setPadding(24, 16, 24, 16);
        messageView.setTextColor(0xFF222222);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.setMargins(8, 8, 8, 8);

        if (isUser) {
            params.gravity = android.view.Gravity.END;
            messageView.setBackgroundColor(0xFFD9EAD3);
        } else {
            params.gravity = android.view.Gravity.START;
            messageView.setBackgroundColor(0xFFFFFFFF);
        }

        messageView.setLayoutParams(params);
        chatContainer.addView(messageView);

        chatScrollView.post(() ->
                chatScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
