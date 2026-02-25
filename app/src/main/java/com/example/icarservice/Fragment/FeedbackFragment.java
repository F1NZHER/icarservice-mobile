package com.example.icarservice.Fragment;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

import com.example.icarservice.R;
import com.example.icarservice.Manager.SessionManager;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;

public class FeedbackFragment extends Fragment {

    private EditText messageEditText;
    private Button sendButton;
    private TextView userInfoTextView;
    private TextView timerTextView;

    // Замените на ваш реальный токен бота и ID чата
    private static final String BOT_TOKEN = "8284097337:AAHTho0ddlevG9T1kmWzcb0DgaAX6wahnws";
    private static final String CHAT_ID = "-1003102626755";

    private SessionManager sessionManager;
    private String userName;
    private String userPhone;
    private int userId;

    // Таймер ограничения отправки (2 минуты = 120000 миллисекунд)
    private static final long TIME_LIMIT = 120000;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 0;

    // Ключи для SharedPreferences
    private static final String PREF_LAST_SEND_TIME = "last_feedback_send_time";
    private static final String PREF_TIMER_RUNNING = "feedback_timer_running";
    private static final String PREF_TIME_LEFT = "feedback_time_left";

    public FeedbackFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Инициализация SessionManager вместо SharedPreferences
        sessionManager = new SessionManager(requireActivity());

        // Получаем данные текущего пользователя
        getUserData();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feedback, container, false);

        // Инициализация UI элементов
        messageEditText = view.findViewById(R.id.messageEditText);
        sendButton = view.findViewById(R.id.sendButton);
        userInfoTextView = view.findViewById(R.id.userInfoTextView);
        timerTextView = view.findViewById(R.id.timerTextView);

        // Обновляем информацию о пользователе
        updateUserInfoDisplay();

        // Обработчик нажатия кнопки отправки
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendFeedbackMessage();
            }
        });

        // Проверяем состояние таймера при создании фрагмента
        checkTimerState();

        return view;
    }

    private void getUserData() {
        if (sessionManager.isLoggedIn()) {
            // Получаем данные текущего авторизованного пользователя
            userName = sessionManager.getUsername();
            userPhone = sessionManager.getPhone();
            userId = sessionManager.getUserId();

            Log.d("FeedbackFragment", "Current user - ID: " + userId + ", Name: " + userName + ", Phone: " + userPhone);
        } else {
            // Если пользователь не авторизован
            userName = "Гость";
            userPhone = "Не авторизован";
            userId = -1;

            Log.w("FeedbackFragment", "User not logged in");
        }
    }

    private void updateUserInfoDisplay() {
        if (userInfoTextView != null) {
            if (sessionManager.isLoggedIn()) {
                String userInfo = "ID: " + userId + "\nИмя: " + userName + "\nТелефон: " + userPhone;
                userInfoTextView.setText(userInfo);
            } else {
                userInfoTextView.setText("Для отправки сообщений необходимо войти в систему");
                sendButton.setEnabled(false);
                sendButton.setText("Войдите для отправки");
            }
        }
    }

    private void checkTimerState() {
        // Используем SharedPreferences только для таймера, но с привязкой к пользователю
        String userTimerKey = PREF_LAST_SEND_TIME + "_" + userId;
        String userTimeLeftKey = PREF_TIME_LEFT + "_" + userId;

        long lastSendTime = sessionManager.getSharedPreferences().getLong(userTimerKey, 0);
        long currentTime = System.currentTimeMillis();
        long timePassed = currentTime - lastSendTime;

        if (lastSendTime > 0 && timePassed < TIME_LIMIT) {
            // Таймер должен быть активен
            timeLeftInMillis = TIME_LIMIT - timePassed;
            startTimerFromSavedState();
        } else {
            // Таймер неактивен или время вышло
            timerTextView.setVisibility(View.GONE);
            sendButton.setEnabled(sessionManager.isLoggedIn());
            sendButton.setText("Отправить сообщение");

            // Очищаем сохраненное состояние если время вышло
            if (lastSendTime > 0 && timePassed >= TIME_LIMIT) {
                clearTimerState();
            }
        }
    }

    private void startTimerFromSavedState() {
        if (timeLeftInMillis > 0) {
            timerTextView.setVisibility(View.VISIBLE);
            sendButton.setEnabled(false);

            countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    timeLeftInMillis = millisUntilFinished;
                    updateTimerText();
                    // Сохраняем оставшееся время
                    saveTimerState(millisUntilFinished);
                }

                @Override
                public void onFinish() {
                    timerFinished();
                }
            }.start();
        }
    }

    private void sendFeedbackMessage() {
        // Проверяем авторизацию
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Для отправки сообщений необходимо войти в систему", Toast.LENGTH_LONG).show();
            return;
        }

        String message = messageEditText.getText().toString().trim();

        // Проверка на пустое сообщение
        if (message.isEmpty()) {
            Toast.makeText(getContext(), "Пожалуйста, введите сообщение", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка данных пользователя
        if (userName == null || userName.equals("Гость")) {
            Toast.makeText(getContext(), "Ошибка: данные пользователя не найдены", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка таймера на основе реального времени
        if (isTimerActive()) {
            Toast.makeText(getContext(), "Пожалуйста, подождите перед отправкой следующего сообщения", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка настроек бота
        if (BOT_TOKEN.equals("YOUR_BOT_TOKEN_HERE") || CHAT_ID.equals("YOUR_CHAT_ID_HERE")) {
            Toast.makeText(getContext(), "Ошибка: бот не настроен. Обратитесь к администратору.", Toast.LENGTH_LONG).show();
            Log.e("FeedbackFragment", "Bot not configured - BOT_TOKEN: " + BOT_TOKEN + ", CHAT_ID: " + CHAT_ID);
            return;
        }

        // Формируем текст сообщения с ID пользователя
        String formattedMessage = "👤 Пользователь ID: " + userId +
                "\n📝 Имя: " + userName +
                "\n📞 Телефон: " + userPhone +
                "\n💬 Сообщение: " + message +
                "\n⏰ Время: " + java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        Log.d("FeedbackFragment", "Sending message from user ID: " + userId);

        // Отправляем сообщение в Telegram
        sendToTelegram(formattedMessage);
    }

    private boolean isTimerActive() {
        String userTimerKey = PREF_LAST_SEND_TIME + "_" + userId;
        long lastSendTime = sessionManager.getSharedPreferences().getLong(userTimerKey, 0);
        long currentTime = System.currentTimeMillis();
        return lastSendTime > 0 && (currentTime - lastSendTime) < TIME_LIMIT;
    }

    private void sendToTelegram(String message) {
        // Показываем индикатор загрузки
        sendButton.setEnabled(false);
        sendButton.setText("Отправка...");

        OkHttpClient client = new OkHttpClient();

        // Создаем JSON для отправки
        JSONObject json = new JSONObject();
        try {
            json.put("chat_id", CHAT_ID);
            json.put("text", message);
        } catch (JSONException e) {
            e.printStackTrace();
            showError("Ошибка формирования сообщения: " + e.getMessage());
            resetButton();
            return;
        }

        // Создаем запрос
        RequestBody body = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                json.toString()
        );

        String url = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage";
        Log.d("FeedbackFragment", "Sending request to: " + url.replace(BOT_TOKEN, "HIDDEN_TOKEN"));

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        // Выполняем запрос асинхронно
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("FeedbackFragment", "Network error: " + e.getMessage());
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showError("Ошибка сети: " + e.getMessage());
                        resetButton();
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseBody = response.body().string();
                final int responseCode = response.code();

                Log.d("FeedbackFragment", "Response code: " + responseCode);

                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (response.isSuccessful()) {
                            showSuccess("Сообщение отправлено!");
                            messageEditText.setText(""); // Очищаем поле ввода
                            startTimer(); // Запускаем таймер после успешной отправки
                        } else {
                            handleErrorResponse(responseCode, responseBody);
                            resetButton();
                        }
                    }
                });
            }
        });
    }

    private void startTimer() {
        // Сохраняем время отправки с привязкой к пользователю
        long currentTime = System.currentTimeMillis();
        String userTimerKey = PREF_LAST_SEND_TIME + "_" + userId;
        String userTimeLeftKey = PREF_TIME_LEFT + "_" + userId;
        String userTimerRunningKey = PREF_TIMER_RUNNING + "_" + userId;

        SharedPreferences.Editor editor = sessionManager.getSharedPreferences().edit();
        editor.putLong(userTimerKey, currentTime);
        editor.putLong(userTimeLeftKey, TIME_LIMIT);
        editor.putBoolean(userTimerRunningKey, true);
        editor.apply();

        timeLeftInMillis = TIME_LIMIT;
        timerTextView.setVisibility(View.VISIBLE);
        sendButton.setEnabled(false);

        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
                // Сохраняем оставшееся время
                saveTimerState(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                timerFinished();
            }
        }.start();
    }

    private void saveTimerState(long millisUntilFinished) {
        String userTimeLeftKey = PREF_TIME_LEFT + "_" + userId;
        SharedPreferences.Editor editor = sessionManager.getSharedPreferences().edit();
        editor.putLong(userTimeLeftKey, millisUntilFinished);
        editor.apply();
    }

    private void timerFinished() {
        clearTimerState();

        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                timerTextView.setVisibility(View.GONE);
                sendButton.setEnabled(sessionManager.isLoggedIn());
                sendButton.setText("Отправить сообщение");
                Toast.makeText(getContext(), "Можно отправить следующее сообщение", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearTimerState() {
        String userTimerKey = PREF_LAST_SEND_TIME + "_" + userId;
        String userTimeLeftKey = PREF_TIME_LEFT + "_" + userId;
        String userTimerRunningKey = PREF_TIMER_RUNNING + "_" + userId;

        SharedPreferences.Editor editor = sessionManager.getSharedPreferences().edit();
        editor.remove(userTimerKey);
        editor.remove(userTimeLeftKey);
        editor.remove(userTimerRunningKey);
        editor.apply();
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;

        String timeLeftFormatted = String.format("Следующее сообщение через: %02d:%02d", minutes, seconds);
        timerTextView.setText(timeLeftFormatted);

        sendButton.setText("Подождите (" + String.format("%02d:%02d", minutes, seconds) + ")");
    }

    private void handleErrorResponse(int responseCode, String responseBody) {
        switch (responseCode) {
            case 404:
                showError("Ошибка 404: Бот или чат не найден. Проверьте токен и Chat ID.");
                break;
            case 400:
                try {
                    JSONObject errorJson = new JSONObject(responseBody);
                    String description = errorJson.optString("description", "Неизвестная ошибка");
                    showError("Ошибка Telegram: " + description);
                } catch (JSONException e) {
                    showError("Ошибка запроса: " + responseBody);
                }
                break;
            case 401:
                showError("Ошибка 401: Неверный токен бота");
                break;
            case 403:
                showError("Ошибка 403: Бот не добавлен в группу или нет прав");
                break;
            default:
                showError("Ошибка сервера: " + responseCode);
        }
    }

    private void showSuccess(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }

    private void resetButton() {
        // Восстанавливаем кнопку только если таймер не активен и пользователь авторизован
        if (!isTimerActive() && sessionManager.isLoggedIn()) {
            sendButton.setEnabled(true);
            sendButton.setText("Отправить сообщение");
        } else {
            // Если таймер активен, обновляем состояние кнопки
            checkTimerState();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Обновляем данные при возвращении на фрагмент
        getUserData();
        updateUserInfoDisplay();
        // Проверяем состояние таймера
        checkTimerState();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}