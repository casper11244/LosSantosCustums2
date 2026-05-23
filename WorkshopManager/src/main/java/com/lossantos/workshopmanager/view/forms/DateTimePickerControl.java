package com.lossantos.workshopmanager.view.forms;

import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Selector visual de fecha (calendario) y hora/minuto (controles numericos).
 * Produce valores ISO locales: {@code YYYY-MM-DDTHH:mm:ss}.
 */
final class DateTimePickerControl extends Region {

    private static final DateTimeFormatter ISO_LOCAL = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final DatePicker datePicker = new DatePicker();
    private final Spinner<Integer> hourSpinner = timeSpinner(0, 23, 9);
    private final Spinner<Integer> minuteSpinner = timeSpinner(0, 59, 0);

    DateTimePickerControl(String isoValue) {
        getStyleClass().add("form-datetime");
        datePicker.getStyleClass().add("form-input");
        datePicker.setPromptText("Elegir fecha");

        if (isoValue != null && !isoValue.isBlank()) {
            applyIso(isoValue.trim());
        }

        HBox timeRow = new HBox(12,
                labeled("Hora", hourSpinner),
                labeled("Minutos", minuteSpinner));
        timeRow.setAlignment(Pos.CENTER_LEFT);
        timeRow.getStyleClass().add("form-datetime-time-row");

        datePicker.setMaxWidth(Double.MAX_VALUE);
        VBox root = new VBox(10, datePicker, timeRow);
        root.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(root);
    }

    void applyDefaultIfEmpty() {
        if (datePicker.getValue() != null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now().withNano(0);
        datePicker.setValue(now.toLocalDate());
        setTime(now.toLocalTime());
    }

    boolean isEmpty() {
        return datePicker.getValue() == null;
    }

    String getIsoDateTime() {
        LocalDate date = datePicker.getValue();
        if (date == null) {
            return null;
        }
        return LocalDateTime.of(
                date,
                LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue(), 0)
        ).format(ISO_LOCAL);
    }

    private void applyIso(String iso) {
        String normalized = iso.replace(' ', 'T');
        try {
            LocalDateTime dt = LocalDateTime.parse(normalized, ISO_LOCAL);
            datePicker.setValue(dt.toLocalDate());
            setTime(dt.toLocalTime());
            return;
        } catch (DateTimeParseException ignored) { }
        try {
            if (normalized.length() >= 10) {
                datePicker.setValue(LocalDate.parse(normalized.substring(0, 10)));
                int tIdx = normalized.indexOf('T');
                if (tIdx > 0 && normalized.length() > tIdx + 1) {
                    setTime(LocalTime.parse(normalized.substring(tIdx + 1)));
                }
            }
        } catch (DateTimeParseException ignored) { }
    }

    private void setTime(LocalTime time) {
        hourSpinner.getValueFactory().setValue(time.getHour());
        minuteSpinner.getValueFactory().setValue(time.getMinute());
    }

    private static VBox labeled(String caption, Spinner<Integer> spinner) {
        Label lbl = new Label(caption);
        lbl.getStyleClass().add("form-datetime-part-label");
        VBox box = new VBox(4, lbl, spinner);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private static Spinner<Integer> timeSpinner(int min, int max, int initial) {
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, initial);
        factory.setConverter(twoDigitConverter(min, max));
        Spinner<Integer> spinner = new Spinner<>(factory);
        spinner.setEditable(true);
        spinner.getStyleClass().add("form-datetime-spinner");
        spinner.setPrefWidth(92);
        return spinner;
    }

    private static StringConverter<Integer> twoDigitConverter(int min, int max) {
        return new StringConverter<>() {
            @Override
            public String toString(Integer value) {
                return value == null ? "" : String.format("%02d", value);
            }

            @Override
            public Integer fromString(String string) {
                if (string == null || string.isBlank()) {
                    return min;
                }
                try {
                    int parsed = Integer.parseInt(string.trim());
                    return Math.max(min, Math.min(max, parsed));
                } catch (NumberFormatException ex) {
                    return min;
                }
            }
        };
    }

}
