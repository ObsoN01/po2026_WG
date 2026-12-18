package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;

public class SamochodController implements SamochodListener {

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
        ustawAktywny(startowy);

        carComboBox.setOnAction(e -> {
            ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
        });

        startButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.wlacz();
            }
        });

        stopButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.wylacz();
            }
        });

        gearUpButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                try {
                    aktualnySamochod.zwiekszBieg();
                } catch (Exception ex) {
                    pokazBlad(ex.getMessage());
                }
            }
        });

        gearDownButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                try {
                    aktualnySamochod.zmniejszBieg();
                } catch (Exception ex) {
                    pokazBlad(ex.getMessage());
                }
            }
        });

        gasUpButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.zwiekszObroty();
            }
        });

        gasDownButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.zmniejszObroty();
            }
        });

        clutchPressButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.wcisnijSprzeglo();
            }
        });

        clutchReleaseButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                aktualnySamochod.zwolnijSprzeglo();
            }
        });

        // Dodawanie nowego samochodu przez osobne okno (Lab 11, czesc V)
        addCarButton.setOnAction(e -> {
            try {
                onAddCarButton();
            } catch (IOException ex) {
                pokazBlad("Nie można otworzyć okna dodawania samochodu: " + ex.getMessage());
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
                    ustawAktywny(aktualnySamochod);
                }
            });
        }

        // Usuwanie samochodu
        removeCarButton.setOnAction(e -> {
            if (aktualnySamochod != null) {
                carComboBox.getItems().remove(aktualnySamochod);
                if (!carComboBox.getItems().isEmpty()) {
                    ustawAktywny(carComboBox.getValue());
                } else {
                    aktualnySamochod = null;
                    refresh();
                }
            }
        });

        // Kliknięcie na mapę -> ustawia cel jazdy (samochód jako wątek jedzie sam)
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

            Pozycja cel = new Pozycja(e.getX(), e.getY());
            aktualnySamochod.jedzDo(cel);
        });

        refresh();
    }

    @Override
    public void update() {
        Platform.runLater(() -> refresh());
    }

    private void ustawAktywny(Samochod nowy) {
        if (aktualnySamochod != null) {
            aktualnySamochod.removeListener(this);
        }
        aktualnySamochod = nowy;
        if (aktualnySamochod != null) {
            aktualnySamochod.addListener(this);
        }
        refresh();
    }

    @FXML
    private void onAddCarButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("dodaj-samochod-view.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Dodaj nowy samochód");
        DodajSamochodController ctrl = loader.getController();
        ctrl.setMainController(this);
        stage.show();
    }

    public void dodajSamochod(Samochod nowy) {
        carComboBox.getItems().add(nowy);
        carComboBox.getSelectionModel().select(nowy);
        ustawAktywny(nowy);
    }

    public boolean nrRejestExists(String nrRejest) {
        for (Samochod s : carComboBox.getItems()) {
            if (s.getNrRejest().equals(nrRejest)) {
                return true;
            }
        }
        return false;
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

        ComboBox<RodzajSilnika> silnikBox = new ComboBox<>();
        silnikBox.getItems().addAll(RodzajSilnika.values());
        // Przy edycji dobierz do listy silnik, ktory juz jest zamontowany w samochodzie
        if (edytowany != null) {
            Silnik aktualny = edytowany.getSilnik();
            for (RodzajSilnika rodzaj : RodzajSilnika.values()) {
                if (rodzaj.pasujeDo(aktualny)) {
                    silnikBox.getSelectionModel().select(rodzaj);
                    break;
                }
            }
        }
        if (silnikBox.getValue() == null) {
            silnikBox.getSelectionModel().selectFirst();
        }

        ComboBox<RodzajSkrzyni> skrzyniaBox = new ComboBox<>();
        skrzyniaBox.getItems().addAll(RodzajSkrzyni.values());
        // Przy edycji dobierz do listy skrzynie, ktora juz jest zamontowana w samochodzie
        if (edytowany != null) {
            SkrzyniaBiegow aktualna = edytowany.getSkrzynia();
            for (RodzajSkrzyni rodzaj : RodzajSkrzyni.values()) {
                if (rodzaj.pasujeDo(aktualna)) {
                    skrzyniaBox.getSelectionModel().select(rodzaj);
                    break;
                }
            }
        }
        if (skrzyniaBox.getValue() == null) {
            skrzyniaBox.getSelectionModel().selectFirst();
        }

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
                        silnikBox.getValue().utworz(),
                        skrzyniaBox.getValue().utworz(),
                        new Pozycja(60, 60),
                        regField.getText().trim(),
                        modelField.getText().trim(),
                        vMax
                );
            } else {
                edytowany.setModel(modelField.getText().trim());
                edytowany.setNrRejest(regField.getText().trim());
                edytowany.setPredkoscMax(vMax);
                edytowany.setSilnik(silnikBox.getValue().utworz());
                edytowany.setSkrzynia(skrzyniaBox.getValue().utworz());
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
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }
}
