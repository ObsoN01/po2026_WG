package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class SamochodController {

    // Samochód
    @FXML private TextField modelTextField;
    @FXML private TextField regNumberTextField;
    @FXML private TextField carWeightTextField;
    @FXML private TextField speedTextField;
    @FXML private TextField carStatusTextField;
    @FXML private Button startButton;
    @FXML private Button stopButton;
    @FXML private Button editCarButton;

    // Skrzynia biegów
    @FXML private TextField gearboxNameTextField;
    @FXML private TextField gearboxPriceTextField;
    @FXML private TextField gearboxWeightTextField;
    @FXML private TextField gearTextField;
    @FXML private Button gearUpButton;
    @FXML private Button gearDownButton;

    // Silnik
    @FXML private TextField engineNameTextField;
    @FXML private TextField enginePriceTextField;
    @FXML private TextField engineWeightTextField;
    @FXML private TextField rpmTextField;
    @FXML private Button gasUpButton;
    @FXML private Button gasDownButton;

    // Sprzęgło
    @FXML private TextField clutchNameTextField;
    @FXML private TextField clutchPriceTextField;
    @FXML private TextField clutchWeightTextField;
    @FXML private TextField clutchStateTextField;
    @FXML private Button clutchPressButton;
    @FXML private Button clutchReleaseButton;

    // Pasek wyboru + mapa
    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private Button addCarButton;
    @FXML private Button removeCarButton;
    @FXML private Pane mapPane;
    @FXML private ImageView carImageView;

    private Samochod aktualnySamochod;
    private int licznikAut = 1;
    private Timeline jazdaTimeline;

    @FXML
    public void initialize() {
        carComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Samochod s) {
                return (s == null) ? "" : s.getModel() + " (" + s.getNrRejest() + ")";
            }
            @Override
            public Samochod fromString(String s) {
                return null;
            }
        });

        Samochod startowy = new Samochod();
        carComboBox.getItems().add(startowy);
        carComboBox.getSelectionModel().select(startowy);
        aktualnySamochod = startowy;

        carComboBox.setOnAction(e -> {
            aktualnySamochod = carComboBox.getValue();
            refresh();
        });

        startButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.wlacz();
                refresh();
            }
        });

        stopButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.wylacz();
                refresh();
            }
        });

        gearUpButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                try {
                    aktualnySamochod.getSkrzynia().zwiekszBieg();
                    refresh();
                } catch (IllegalStateException ex) {
                    pokazBlad(ex.getMessage());
                }
            }
        });

        gearDownButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                try {
                    aktualnySamochod.getSkrzynia().zmniejszBieg();
                    refresh();
                } catch (IllegalStateException ex) {
                    pokazBlad(ex.getMessage());
                }
            }
        });

        gasUpButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.getSilnik().zwiekszObroty(500);
                refresh();
            }
        });

        gasDownButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.getSilnik().zmniejszObroty(500);
                refresh();
            }
        });

        clutchPressButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.getSkrzynia().getSprzeglo().wcisnij();
                refresh();
            }
        });

        clutchReleaseButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.getSkrzynia().getSprzeglo().zwolnij();
                refresh();
            }
        });

        // Dodawanie nowego samochodu przez okienko
        addCarButton.setOnAction(e -> {
            Samochod nowy = pokazOknoSamochodu(null);
            if (nowy != null) {
                carComboBox.getItems().add(nowy);
                carComboBox.getSelectionModel().select(nowy);
                aktualnySamochod = nowy;
                refresh();
            }
        });

        // Edycja aktualnego samochodu
        if (editCarButton != null) {
            editCarButton.setOnAction(e -> {
                if (aktualnySamochod == null) {
                    pokazBlad("Wybierz samochód do modyfikacji!");
                    return;
                }
                if (aktualnySamochod.isStanWlaczenia()) {
                    pokazBlad("Wyłącz samochód przed modyfikacją!");
                    return;
                }
                Samochod poEdycji = pokazOknoSamochodu(aktualnySamochod);
                if (poEdycji != null) {
                    int idx = carComboBox.getSelectionModel().getSelectedIndex();
                    carComboBox.getItems().set(idx, aktualnySamochod);
                    carComboBox.getSelectionModel().select(idx);
                    refresh();
                }
            });
        }

        // Usuwanie samochodu (z zatrzymaniem wątku jazdy)
        removeCarButton.setOnAction(e -> {
            if (aktualnySamochod != null) {

                carComboBox.getItems().remove(aktualnySamochod);
                if (!carComboBox.getItems().isEmpty()) {
                    carComboBox.getSelectionModel().selectFirst();
                    aktualnySamochod = carComboBox.getValue();
                } else {
                    aktualnySamochod = null;
                }
                refresh();
            }
        });

        // Kliknięcie na mapę -> płynna jazda co 100 ms według Pozycja.przemiesc
        mapPane.setOnMouseClicked(e -> {
            if (aktualnySamochod == null) return;
            if (!aktualnySamochod.isStanWlaczenia()) {
                pokazBlad("Najpierw włącz samochód!");
                return;
            }
            if (aktualnySamochod.getSkrzynia().getSprzeglo().isStanSprzegla()) {
                pokazBlad("Zwolnij sprzęgło, aby ruszyć!");
                return;
            }
            if (aktualnySamochod.getAktPredkosc() <= 0) {
                pokazBlad("Wrzuć bieg (pamiętaj o sprzęgle), aby ruszyć!");
                return;
            }

            if (jazdaTimeline != null) {
                jazdaTimeline.stop();
            }

            Pozycja cel = new Pozycja(e.getX(), e.getY());
            Samochod jadacy = aktualnySamochod;

            jazdaTimeline = new Timeline(new KeyFrame(Duration.millis(100), ev -> {
                if (!jadacy.isStanWlaczenia()) {
                    jazdaTimeline.stop();
                    refresh();
                    return;
                }
                // Gdy sprzęgło wciśnięte lub luz (0 km/h), auto stoi i czeka na puszczenie sprzęgła
                if (jadacy.getAktPredkosc() <= 0) {
                    refresh();
                    return;
                }

                jadacy.getAktPozycja().przemiesc(0.1, jadacy.getAktPredkosc(), cel);
                refresh();

                if (jadacy.getAktPozycja().getX() == cel.getX()
                        && jadacy.getAktPozycja().getY() == cel.getY()) {
                    jazdaTimeline.stop();
                }
            }));
            jazdaTimeline.setCycleCount(Timeline.INDEFINITE);
            jazdaTimeline.play();
        });

        refresh();
    }

    private Samochod pokazOknoSamochodu(Samochod edytowany) {
        Dialog<Samochod> dialog = new Dialog<>();
        dialog.setTitle(edytowany == null ? "Nowy samochód" : "Modyfikacja samochodu");
        dialog.setHeaderText(edytowany == null ? "Skonfiguruj nowy samochód" : "Zmień dane lub części samochodu");

        ButtonType zapiszBtn = new ButtonType("Zapisz", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(zapiszBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        TextField modelField = new TextField(edytowany != null ? edytowany.getModel() : "Sport");
        TextField regField = new TextField(edytowany != null ? edytowany.getNrRejest() : "KR " + String.format("%05d", ++licznikAut));
        TextField maxSpeedField = new TextField(edytowany != null ? String.valueOf(edytowany.getPredkoscMax()) : "240");

        ComboBox<Silnik> silnikBox = new ComboBox<>();
        silnikBox.getItems().addAll(
                new Silnik("BMW", "B58TU2", 180.0, 8000.0, 7000, 800),
                new Silnik("Audi", "V6 TFSI", 190.0, 9000.0, 7500, 800),
                new Silnik("VW", "1.4 TSI", 130.0, 4500.0, 6000, 750)
        );
        silnikBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Silnik s) {
                return s == null ? "" : s.getProducent() + " " + s.getModel() + " (max " + s.getMaxObroty() + " RPM)";
            }
            @Override public Silnik fromString(String s) { return null; }
        });
        silnikBox.getSelectionModel().selectFirst();

        ComboBox<SkrzyniaBiegow> skrzyniaBox = new ComboBox<>();
        Sprzeglo s1 = new Sprzeglo("SACHS", "RCS 1/200", 15.0, 800.0);
        Sprzeglo s2 = new Sprzeglo("LUK", "RepSet", 12.0, 650.0);
        skrzyniaBox.getItems().addAll(
                new SkrzyniaBiegow("ZF", "8HP", 85.0, 3500.0, 8, s1,
                        new double[]{-0.2694, 0.1905, 0.4604, 0.5814, 0.7599, 1.0, 1.2165, 1.5625, 1.85}),
                new SkrzyniaBiegow("Getrag", "6MT", 70.0, 2800.0, 6, s2,
                        new double[]{-0.25, 0.20, 0.45, 0.70, 1.0, 1.25, 1.50})
        );
        skrzyniaBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(SkrzyniaBiegow sk) {
                return sk == null ? "" : sk.getProducent() + " " + sk.getModel() + " (" + sk.getIloscBiegow() + " biegów)";
            }
            @Override public SkrzyniaBiegow fromString(String s) { return null; }
        });
        skrzyniaBox.getSelectionModel().selectFirst();

        grid.add(new Label("Model:"), 0, 0);
        grid.add(modelField, 1, 0);
        grid.add(new Label("Nr rejestracyjny:"), 0, 1);
        grid.add(regField, 1, 1);
        grid.add(new Label("Prędkość max:"), 0, 2);
        grid.add(maxSpeedField, 1, 2);
        grid.add(new Label("Silnik:"), 0, 3);
        grid.add(silnikBox, 1, 3);
        grid.add(new Label("Skrzynia biegów:"), 0, 4);
        grid.add(skrzyniaBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != zapiszBtn) return null;
            double vMax;
            try {
                vMax = Double.parseDouble(maxSpeedField.getText().trim());
            } catch (NumberFormatException ex) {
                pokazBlad("Niepoprawna prędkość maksymalna!");
                return null;
            }
            if (edytowany == null) {
                return new Samochod(
                        silnikBox.getValue(),
                        skrzyniaBox.getValue(),
                        new Pozycja(60, 60),
                        regField.getText().trim(),
                        modelField.getText().trim(),
                        vMax
                );
            } else {
                edytowany.setModel(modelField.getText().trim());
                edytowany.setNrRejest(regField.getText().trim());
                edytowany.setPredkoscMax(vMax);
                edytowany.setSilnik(silnikBox.getValue());
                edytowany.setSkrzynia(skrzyniaBox.getValue());
                return edytowany;
            }
        });

        return dialog.showAndWait().orElse(null);
    }

    private void refresh() {
        if (aktualnySamochod == null) {
            modelTextField.clear();
            regNumberTextField.clear();
            carWeightTextField.clear();
            speedTextField.clear();
            carStatusTextField.clear();
            gearboxNameTextField.clear();
            gearboxPriceTextField.clear();
            gearboxWeightTextField.clear();
            gearTextField.clear();
            engineNameTextField.clear();
            enginePriceTextField.clear();
            engineWeightTextField.clear();
            rpmTextField.clear();
            clutchNameTextField.clear();
            clutchPriceTextField.clear();
            clutchWeightTextField.clear();
            clutchStateTextField.clear();
            carImageView.setVisible(false);
            return;
        }

        carImageView.setVisible(true);

        modelTextField.setText(aktualnySamochod.getModel());
        regNumberTextField.setText(aktualnySamochod.getNrRejest());
        carWeightTextField.setText(aktualnySamochod.getWaga() + " kg");
        speedTextField.setText(String.format("%.1f km/h", aktualnySamochod.getAktPredkosc()));
        carStatusTextField.setText(aktualnySamochod.isStanWlaczenia() ? "Włączony" : "Wyłączony");

        SkrzyniaBiegow skrzynia = aktualnySamochod.getSkrzynia();
        gearboxNameTextField.setText(skrzynia.getProducent() + " " + skrzynia.getModel());
        gearboxPriceTextField.setText(skrzynia.getCena() + " zł");
        gearboxWeightTextField.setText(skrzynia.getWaga() + " kg");
        gearTextField.setText(String.valueOf(skrzynia.getAktBieg()));

        Silnik silnik = aktualnySamochod.getSilnik();
        engineNameTextField.setText(silnik.getProducent() + " " + silnik.getModel());
        enginePriceTextField.setText(silnik.getCena() + " zł");
        engineWeightTextField.setText(silnik.getWaga() + " kg");
        rpmTextField.setText(silnik.getObroty() + " RPM");

        Sprzeglo sprzeglo = skrzynia.getSprzeglo();
        clutchNameTextField.setText(sprzeglo.getProducent() + " " + sprzeglo.getModel());
        clutchPriceTextField.setText(sprzeglo.getCena() + " zł");
        clutchWeightTextField.setText(sprzeglo.getWaga() + " kg");
        clutchStateTextField.setText(sprzeglo.isStanSprzegla() ? "Wciśnięte" : "Zwolnione");

        // Wyśrodkowanie ikony na współrzędnych samochodu
        carImageView.setLayoutX(aktualnySamochod.getAktPozycja().getX() - carImageView.getFitWidth() / 2.0);
        carImageView.setLayoutY(aktualnySamochod.getAktPozycja().getY() - carImageView.getFitHeight() / 2.0);
    }

    private void pokazBlad(String tresc) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Uwaga");
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }
}