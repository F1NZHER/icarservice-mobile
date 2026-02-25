package com.example.icarservice.Utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

public class PhoneMaskWatcher implements TextWatcher {

    private EditText editText;
    private boolean isUpdating;
    private String previousText = "";

    public PhoneMaskWatcher(EditText editText) {
        this.editText = editText;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        previousText = s.toString();
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Не используется
    }

    @Override
    public void afterTextChanged(Editable editable) {
        if (isUpdating) {
            return;
        }

        String text = editable.toString();

        // Если текст пустой, устанавливаем +7
        if (text.isEmpty()) {
            setText("+7");
            return;
        }

        // Если текст начинается не с +7, исправляем
        if (!text.startsWith("+7")) {
            // Убираем все нецифровые символы
            String digits = text.replaceAll("\\D", "");

            // Формируем правильный номер
            String newText;
            if (digits.isEmpty()) {
                newText = "+7";
            } else {
                // Если есть цифры, добавляем их после +7
                if (digits.startsWith("7") || digits.startsWith("8")) {
                    // Если первая цифра 7 или 8, убираем её (так как +7 уже есть)
                    newText = "+7" + digits.substring(1);
                } else {
                    newText = "+7" + digits;
                }
            }

            // Ограничиваем длину (7 + 10 цифр = 12 символов)
            if (newText.length() > 12) {
                newText = newText.substring(0, 12);
            }

            setText(newText);
            return;
        }

        // Если текст начинается с +7, обрабатываем остальные символы
        String afterPlus = text.substring(2);

        // Убираем все нецифровые символы из остальной части
        String digits = afterPlus.replaceAll("\\D", "");

        // Ограничиваем количество цифр до 10
        if (digits.length() > 10) {
            digits = digits.substring(0, 10);
        }

        // Формируем новый текст
        String newText = "+7" + digits;

        // Если текст изменился, обновляем
        if (!newText.equals(text)) {
            setText(newText);
        }
    }

    private void setText(String text) {
        isUpdating = true;
        editText.setText(text);

        // Устанавливаем курсор в конец
        editText.setSelection(text.length());

        isUpdating = false;
    }

    // Метод для получения чистого номера (только цифры, включая 7)
    public static String getCleanNumber(EditText editText) {
        String text = editText.getText().toString();
        // Убираем + и оставляем только цифры
        return text.replaceAll("\\+", "");
    }
}