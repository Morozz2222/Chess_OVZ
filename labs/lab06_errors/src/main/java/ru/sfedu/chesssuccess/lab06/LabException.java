package ru.sfedu.chesssuccess.lab06;

// Собственное проверяемое исключение уровня библиотеки для ошибок ввода-вывода и валидации.
public class LabException extends Exception {

    public LabException(String message) {
        super(message);
    }

    public LabException(String message, Throwable cause) {
        super(message, cause);
    }
}
