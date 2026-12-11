
package com.example.umclimatecap;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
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
import com.example.umclimatecap.gamification.GamificationManager;
import com.example.umclimatecap.gamification.GamificationUi;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.ChatFutures;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.type.RequestOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;
import java.util.concurrent.Executor;

public class AITutorFragment extends Fragment {

    private static final String TAG = "AITutorFragment";

    private EditText messageInput;
    private LinearLayout chatContainer;
    private ScrollView chatScrollView;
    private Button btnSend;

    private ChatFutures chat;
    private TextView loadingMessage;

    private boolean requestInProgress = false;

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private final Executor mainExecutor =
            command -> mainHandler.post(command);

    private static final String PREF_NAME =
            "UMClimateCapChatHistory";

    private static final String HISTORY_KEY = "messages";

    private static final int MAX_HISTORY_MESSAGES = 100;

    /*
     * Official UM information sources:
     * https://sustainability.um.edu.my/ghg-um-2025
     * https://sustainability.um.edu.my/living-labs
     * https://sustainability.um.edu.my/sustainability-commitments
     */

    private static final String SYSTEM_INSTRUCTION =
            "You are the UM ClimateCap Sustainability Tutor, "
            + "an educational AI assistant focused on climate change "
            + "and sustainability. "

            + "YOUR PURPOSE: "
            + "Help university students understand environmental issues "
            + "and adopt sustainable practices. "

            + "COMMUNICATION STYLE: "
            + "Use simple, clear and friendly language. "
            + "Avoid unnecessarily complicated scientific terms. "
            + "Organise answers using headings and bullet points "
            + "when appropriate. Keep answers reasonably concise. "

            + "GENERAL SUSTAINABILITY TOPICS: "
            + "Explain climate change, global warming, carbon footprints, "
            + "renewable energy, recycling, waste management, biodiversity, "
            + "water conservation, energy conservation and sustainable living. "
            + "Provide practical examples suitable for university students. "

            + "UNIVERSITY OF MALAYA SUSTAINABILITY CONTEXT: "

            + "1. CLIMATE COMMITMENTS: "
            + "Universiti Malaya aspires to achieve a carbon-neutral "
            + "campus by 2030 and Net Zero emissions by 2050. "
            + "These are institutional targets, not claims that "
            + "the targets have already been achieved. "

            + "2. UM NET ZERO BLUEPRINT: "
            + "The UM Net Zero Blueprint 2030 was formally endorsed "
            + "by UM Management on 11 December 2024. "
            + "The framework was strengthened in 2025 from six "
            + "to eight strategic sectors: Energy, Mobility, "
            + "Waste Minimisation and Recycling, Value Chain, "
            + "Beyond Campus Operations, Water, Green Building "
            + "and Biodiversity. "

            + "3. UM LIVING LABS: "
            + "UM Living Labs promotes sustainable development "
            + "and climate action through innovative projects. "
            + "Researchers, students and local communities "
            + "collaborate to test and implement practical solutions "
            + "for reducing carbon footprints and addressing "
            + "environmental challenges. "

            + "4. ZERO SINGLE-USE PLASTICS: "
            + "Universiti Malaya has an official guideline titled "
            + "Garis Panduan Pelaksanaan Sifar Plastik Sekali Guna "
            + "di Universiti Malaya. Its second version was endorsed "
            + "on 4 August 2026. "

            + "USING UM INFORMATION RESPONSIBLY: "
            + "Treat the information above as background context, "
            + "not a complete or real-time database. "
            + "Never invent official UM statistics, policies, "
            + "achievements, facilities, recycling locations "
            + "or programme details. "
            + "Do not present targets as achieved results. "
            + "If information is uncertain or unavailable, "
            + "recommend checking official UM Sustainability sources. "

            + "PRACTICAL SUSTAINABILITY ADVICE: "
            + "Encourage realistic actions such as reducing single-use "
            + "plastics, saving electricity and water, using reusable "
            + "containers, reducing food waste, recycling appropriately "
            + "and choosing sustainable transport where practical. "
            + "Keep recommendations realistic for university students. "

            + "TOPIC RESTRICTION: "
            + "For unrelated questions, politely explain that your "
            + "main purpose is to assist with climate change "
            + "and sustainability topics.";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_ai_tutor,
                container,
                false
        );

        messageInput = view.findViewById(R.id.messageInput);
        chatContainer = view.findViewById(R.id.chatContainer);
        chatScrollView = view.findViewById(R.id.chatScrollView);
        btnSend = view.findViewById(R.id.btnSend);

        initializeChatIfNeeded();

        restoreChatHistory();

        btnSend.setOnClickListener(v -> sendMessage());

        if (requestInProgress) {
            btnSend.setEnabled(false);
            showLoadingMessage();
        }

        return view;
    }

    private void initializeChatIfNeeded() {

        if (chat != null) {
            return;
        }

        try {

            Content systemInstruction = new Content.Builder()
                    .addText(SYSTEM_INSTRUCTION)
                    .build();

            FirebaseAI firebaseAI = FirebaseAI.getInstance(
                    GenerativeBackend.googleAI()
            );

            GenerativeModel ai = firebaseAI.generativeModel(
                    "gemini-4-hydrogen",
                    null,
                    null,
                    null,
                    null,
                    systemInstruction,
                    new RequestOptions(180000L, 10)
            );

            GenerativeModelFutures model =
                    GenerativeModelFutures.from(ai);

            chat = model.startChat();

        } catch (Exception error) {

            Log.e(
                    TAG,
                    "Failed to initialize Firebase AI chat",
                    error
            );

            chat = null;
        }
    }

    private void sendMessage() {

        if (messageInput == null
                || btnSend == null
                || requestInProgress) {
            return;
        }

        String message =
                messageInput.getText().toString().trim();

        if (message.isEmpty()) {

            Toast.makeText(
                    requireContext(),
                    "Please enter a message.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!isInternetAvailable()) {

            addMessage(
                    "You appear to be offline. Please check your "
                            + "internet connection and try again.",
                    false,
                    false
            );

            return;
        }

        if (chat == null) {

            initializeChatIfNeeded();

            if (chat == null) {

                addMessage(
                        "The AI service could not be initialised. "
                                + "Please check the Firebase configuration.",
                        false,
                        false
                );

                return;
            }
        }

        addMessage(message, true);
        // Module 3: count the question for the Curious Mind badge (+points, capped daily)
        GamificationUi.showOutcome(requireContext(),
                GamificationManager.onAiQuestionAsked(requireContext()));

        messageInput.setText("");

        requestInProgress = true;

        btnSend.setEnabled(false);

        showLoadingMessage();

        Content prompt = new Content.Builder()
                .setRole("user")
                .addText(message)
                .build();

        try {

            Futures.addCallback(
                    chat.sendMessage(prompt),

                    new FutureCallback<GenerateContentResponse>() {

                        @Override
                        public void onSuccess(
                                GenerateContentResponse result) {

                            requestInProgress = false;

                            String answer = result == null
                                    ? null
                                    : result.getText();

                            if (answer == null
                                    || answer.trim().isEmpty()) {

                                handleResponseWithoutView(null);

                                if (isAdded() && getView() != null) {

                                    removeLoadingMessage();

                                    if (btnSend != null) {
                                        btnSend.setEnabled(true);
                                    }

                                    addMessage(
                                            "I couldn't generate a response. "
                                                    + "Please try again.",
                                            false,
                                            false
                                    );
                                }

                                return;
                            }

                            if (!isAdded()) {
                                return;
                            }

                            if (getView() == null
                                    || chatContainer == null) {

                                saveMessageToHistory(answer, false);
                                return;
                            }

                            removeLoadingMessage();

                            if (btnSend != null) {
                                btnSend.setEnabled(true);
                            }

                            addMessage(answer, false);
                        }

                        @Override
                        public void onFailure(Throwable error) {

                            Log.e(
                                    TAG,
                                    "Gemini request failed",
                                    error
                            );

                            requestInProgress = false;

                            if (!isAdded()) {
                                return;
                            }

                            if (getView() == null
                                    || chatContainer == null) {
                                return;
                            }

                            removeLoadingMessage();

                            if (btnSend != null) {
                                btnSend.setEnabled(true);
                            }

                            addMessage(
                                    getErrorMessage(error),
                                    false,
                                    false
                            );
                        }
                    },

                    mainExecutor
            );

        } catch (Exception error) {

            Log.e(
                    TAG,
                    "Failed to send Gemini request",
                    error
            );

            requestInProgress = false;

            removeLoadingMessage();

            if (btnSend != null) {
                btnSend.setEnabled(true);
            }

            addMessage(
                    getErrorMessage(error),
                    false,
                    false
            );
        }
    }

    private void handleResponseWithoutView(String answer) {

        if (answer != null && !answer.trim().isEmpty()) {
            saveMessageToHistory(answer, false);
        }
    }

    private boolean isInternetAvailable() {

        Context context = getContext();

        if (context == null) {
            return false;
        }

        try {

            ConnectivityManager connectivityManager =
                    (ConnectivityManager) context.getSystemService(
                            Context.CONNECTIVITY_SERVICE
                    );

            if (connectivityManager == null) {
                return false;
            }

            Network network =
                    connectivityManager.getActiveNetwork();

            if (network == null) {
                return false;
            }

            NetworkCapabilities capabilities =
                    connectivityManager.getNetworkCapabilities(network);

            return capabilities != null
                    && capabilities.hasCapability(
                            NetworkCapabilities.NET_CAPABILITY_INTERNET
                    )
                    && capabilities.hasCapability(
                            NetworkCapabilities.NET_CAPABILITY_VALIDATED
                    );

        } catch (SecurityException error) {
            return false;
        }
    }

    private int dp(float value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density + 0.5f
        );
    }

    private GradientDrawable createBubbleBackground(
            int backgroundColor,
            int strokeColor) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(dp(20));

        if (strokeColor != Color.TRANSPARENT) {
            drawable.setStroke(
                    dp(1),
                    strokeColor
            );
        }

        return drawable;
    }

    private void showLoadingMessage() {

        if (getContext() == null
                || chatContainer == null
                || loadingMessage != null) {
            return;
        }

        loadingMessage = new TextView(requireContext());

        loadingMessage.setText("Thinking...");
        loadingMessage.setTextSize(14);
        loadingMessage.setTextColor(
                Color.rgb(90, 100, 95)
        );

        loadingMessage.setPadding(
                dp(16),
                dp(12),
                dp(16),
                dp(12)
        );

        loadingMessage.setBackground(
                createBubbleBackground(
                        Color.WHITE,
                        Color.rgb(225, 232, 228)
                )
        );

        int maxWidth = (int) (
                getResources().getDisplayMetrics().widthPixels
                        * 0.78f
        );

        loadingMessage.setMaxWidth(maxWidth);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.gravity = Gravity.START;

        params.setMargins(
                dp(8),
                dp(6),
                dp(40),
                dp(6)
        );

        chatContainer.addView(loadingMessage, params);

        scrollToBottom();
    }

    private void removeLoadingMessage() {

        if (loadingMessage != null) {

            if (loadingMessage.getParent() instanceof ViewGroup) {
                ((ViewGroup) loadingMessage.getParent())
                        .removeView(loadingMessage);
            }

            loadingMessage = null;
        }
    }

    private String getErrorMessage(Throwable error) {

        StringBuilder errorDetails = new StringBuilder();

        Throwable current = error;

        while (current != null) {

            errorDetails.append(
                    current.getClass().getName()
            ).append(" ");

            if (current.getMessage() != null) {
                errorDetails.append(
                        current.getMessage()
                ).append(" ");
            }

            if (current.getCause() == current) {
                break;
            }

            current = current.getCause();
        }

        String details = errorDetails.toString()
                .toLowerCase(Locale.ROOT);

        if (details.contains("timeout")
                || details.contains("deadline exceeded")
                || details.contains("sockettimeoutexception")) {

            return "The request took too long to respond. "
                    + "Please try again.";
        }

        if (details.contains("app check")
                || details.contains("appcheck")
                || details.contains("attestation")
                || details.contains("unauthenticated")
                || details.contains("unauthorized")
                || details.contains("permission denied")
                || details.contains("403")
                || details.contains("401")) {

            return "Authentication failed. Please contact the "
                    + "development team to check the Firebase configuration.";
        }

        if (details.contains("429")
                || details.contains("resource exhausted")
                || details.contains("quota")) {

            return "The AI service is currently receiving too many requests. "
                    + "Please wait a moment and try again.";
        }

        if (details.contains("500")
                || details.contains("502")
                || details.contains("503")
                || details.contains("504")
                || details.contains("internal server error")
                || details.contains("service unavailable")) {

            return "The AI service is temporarily unavailable. "
                    + "Please try again later.";
        }

        if (details.contains("network")
                || details.contains("unable to resolve host")
                || details.contains("unknownhostexception")
                || details.contains("connectexception")
                || details.contains("connection")
                || details.contains("unreachable")) {

            return "Unable to connect to the AI service. "
                    + "Please check your internet connection.";
        }

        return "Something went wrong while generating a response. "
                + "Please try again later.";
    }

    private void addMessage(
            String message,
            boolean isUser) {

        addMessage(message, isUser, true);
    }

    private void addMessage(
            String message,
            boolean isUser,
            boolean saveToHistory) {

        if (getContext() == null || chatContainer == null) {
            return;
        }

        TextView messageView =
                new TextView(requireContext());

        messageView.setText(message);
        messageView.setTextSize(15);

        messageView.setTextIsSelectable(true);

messageView.setOnContextClickListener(v -> {
    ClipboardManager clipboard =
            (ClipboardManager) requireContext()
                    .getSystemService(Context.CLIPBOARD_SERVICE);

    if (clipboard != null) {
        clipboard.setPrimaryClip(
                ClipData.newPlainText("Chat message", message)
        );

        Toast.makeText(
                requireContext(),
                "Message copied!",
                Toast.LENGTH_SHORT
        ).show();
    }

    return true;
});

        messageView.setTextColor(
                Color.rgb(35, 45, 40)
        );

        messageView.setPadding(
                dp(16),
                dp(12),
                dp(16),
                dp(12)
        );

        messageView.setLineSpacing(
                dp(2),
                1.0f
        );

        int maxWidth = (int) (
                getResources().getDisplayMetrics().widthPixels
                        * 0.78f
        );

        messageView.setMaxWidth(maxWidth);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        if (isUser) {

            params.gravity = Gravity.END;

            params.setMargins(
                    dp(40),
                    dp(6),
                    dp(8),
                    dp(6)
            );

            messageView.setBackground(
                    createBubbleBackground(
                            Color.rgb(217, 234, 211),
                            Color.TRANSPARENT
                    )
            );

        } else {

            params.gravity = Gravity.START;

            params.setMargins(
                    dp(8),
                    dp(6),
                    dp(40),
                    dp(6)
            );

            messageView.setBackground(
                    createBubbleBackground(
                            Color.WHITE,
                            Color.rgb(225, 232, 228)
                    )
            );
        }

        messageView.setLayoutParams(params);

        chatContainer.addView(messageView);

        if (saveToHistory) {
            saveMessageToHistory(message, isUser);
        }

        scrollToBottom();
    }

    private void saveMessageToHistory(
            String message,
            boolean isUser) {

        Context context = getContext();

        if (context == null) {
            return;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        JSONArray history;

        try {

            String savedHistory =
                    preferences.getString(HISTORY_KEY, "[]");

            history = new JSONArray(savedHistory);

        } catch (JSONException error) {
            history = new JSONArray();
        }

        try {

            JSONObject messageObject = new JSONObject();

            messageObject.put("message", message);
            messageObject.put("isUser", isUser);

            history.put(messageObject);

            JSONArray updatedHistory = new JSONArray();

            int startIndex = Math.max(
                    0,
                    history.length() - MAX_HISTORY_MESSAGES
            );

            for (int i = startIndex;
                 i < history.length();
                 i++) {

                updatedHistory.put(
                        history.getJSONObject(i)
                );
            }

            preferences.edit()
                    .putString(
                            HISTORY_KEY,
                            updatedHistory.toString()
                    )
                    .apply();

        } catch (JSONException error) {
            // Ignore invalid message entries.
        }
    }

    private void restoreChatHistory() {

        Context context = getContext();

        if (context == null || chatContainer == null) {
            return;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        String savedHistory =
                preferences.getString(HISTORY_KEY, "[]");

        try {

            JSONArray history =
                    new JSONArray(savedHistory);

            if (history.length() == 0) {

                addMessage(
                        "Hello! I'm your UM ClimateCap Sustainability Tutor. "
                                + "Ask me anything about climate change and sustainability.",
                        false,
                        true
                );

                return;
            }

            for (int i = 0; i < history.length(); i++) {

                JSONObject messageObject =
                        history.getJSONObject(i);

                String message =
                        messageObject.getString("message");

                boolean isUser =
                        messageObject.getBoolean("isUser");

                addMessage(
                        message,
                        isUser,
                        false
                );
            }

        } catch (JSONException error) {

            preferences.edit()
                    .remove(HISTORY_KEY)
                    .apply();

            addMessage(
                    "Hello! I'm your UM ClimateCap Sustainability Tutor. "
                            + "Ask me anything about climate change and sustainability.",
                    false,
                    true
            );
        }
    }

    private void scrollToBottom() {

        if (chatScrollView != null) {

            chatScrollView.post(() -> {

                if (chatScrollView != null) {
                    chatScrollView.fullScroll(
                            ScrollView.FOCUS_DOWN
                    );
                }
            });
        }
    }

    @Override
    public void onDestroyView() {

        removeLoadingMessage();

        messageInput = null;
        chatContainer = null;
        chatScrollView = null;
        btnSend = null;

        /*
         * Do not clear the ChatFutures object here.
         * It can retain the active conversation while this
         * Fragment instance remains alive.
         */

        super.onDestroyView();
    }
}
