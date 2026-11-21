
package com.example.umclimatecap;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AITutorFragment extends Fragment {

    private EditText messageInput;
    private LinearLayout chatContainer;
    private ScrollView chatScrollView;
    private Button btnSend;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_ai_tutor, container, false);

        messageInput = view.findViewById(R.id.messageInput);
        chatContainer = view.findViewById(R.id.chatContainer);
        chatScrollView = view.findViewById(R.id.chatScrollView);
        btnSend = view.findViewById(R.id.btnSend);

        addMessage("Hello! I'm your UM ClimateCap Sustainability Tutor. "
                + "Ask me anything about climate change and sustainability.", false);

        btnSend.setOnClickListener(v -> sendMessage());

        return view;
    }

    private void sendMessage() {

        String message = messageInput.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(requireContext(),
                    "Please enter a message.", Toast.LENGTH_SHORT).show();
            return;
        }

        addMessage(message, true);

        messageInput.setText("");

        // Temporary response until Gemini API is integrated.
        addMessage("Thanks for your question! I'm preparing an AI-powered "
                + "response for you. Gemini integration will be added next.", false);
    }

    private void addMessage(String message, boolean isUser) {

        TextView messageView = new TextView(requireContext());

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
            params.gravity = Gravity.END;
            messageView.setBackgroundColor(0xFFD9EAD3);
        } else {
            params.gravity = Gravity.START;
            messageView.setBackgroundColor(0xFFFFFFFF);
        }

        messageView.setLayoutParams(params);
        chatContainer.addView(messageView);

        chatScrollView.post(() ->
                chatScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
