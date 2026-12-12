package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;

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

    @FXML
    public void initialize() {
        // Ładne wyświetlanie samochodów w ComboBox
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

        // Domyślny samochód na start
        Samochod startowy = new Samochod();
        carComboBox.getItems().add(startowy);
        carComboBox.getSelectionModel().select(startowy);
        aktualnySamochod = startowy;

        carComboBox.setOnAction(e -> {
            aktualnySamochod = carComboBox.getValue();
            refresh();
        });

        // Akcje samochodu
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

        // Akcje skrzyni biegów (z obsługą wyjątku bez sprzęgła!)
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

        // Akcje silnika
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

        // Akcje sprzęgła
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

        // Dodawanie i usuwanie samochodu
        addCarButton.setOnAction(e -> {
            licznikAut++;
            Sprzeglo sprzeglo = new Sprzeglo("SACHS", "Sport", 14.0, 900.0);
            double[] przelozenia = {-0.25, 0.20, 0.45, 0.70, 1.0, 1.3, 1.6};
            SkrzyniaBiegow skrzynia = new SkrzyniaBiegow("Getrag", "6MT", 72.0, 3200.0, 6, sprzeglo, przelozenia);
            Silnik silnik = new Silnik("Audi", "V6 TFSI", 190.0, 9000.0, 7200, 800);
            Samochod nowy = new Samochod(silnik, skrzynia, new Pozycja(60, 60),
                    "KR " + String.format("%05d", licznikAut), "Sport #" + licznikAut, 260.0);

            carComboBox.getItems().add(nowy);
            carComboBox.getSelectionModel().select(nowy);
            aktualnySamochod = nowy;
            refresh();
        });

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

        // Kliknięcie na mapę -> jazda do wskazanego punktu
        mapPane.setOnMouseClicked(e -> {
            if (aktualnySamochod != null) {
                if (!aktualnySamochod.isStanWlaczenia()) {
                    pokazBlad("Najpierw włącz samochód!");
                    return;
                }
                if (aktualnySamochod.getAktPredkosc() <= 0) {
                    pokazBlad("Wrzuć bieg (pamiętaj o sprzęgle), aby ruszyć!");
                    return;
                }
                aktualnySamochod.jedzDo(new Pozycja(e.getX(), e.getY()));
                refresh();
            }
        });

        refresh();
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

        // Samochód
        modelTextField.setText(aktualnySamochod.getModel());
        regNumberTextField.setText(aktualnySamochod.getNrRejest());
        carWeightTextField.setText(aktualnySamochod.getWaga() + " kg");
        speedTextField.setText(String.format("%.1f km/h", aktualnySamochod.getAktPredkosc()));
        carStatusTextField.setText(aktualnySamochod.isStanWlaczenia() ? "Włączony" : "Wyłączony");

        // Skrzynia
        SkrzyniaBiegow skrzynia = aktualnySamochod.getSkrzynia();
        gearboxNameTextField.setText(skrzynia.getProducent() + " " + skrzynia.getModel());
        gearboxPriceTextField.setText(skrzynia.getCena() + " zł");
        gearboxWeightTextField.setText(skrzynia.getWaga() + " kg");
        gearTextField.setText(String.valueOf(skrzynia.getAktBieg()));

        // Silnik
        Silnik silnik = aktualnySamochod.getSilnik();
        engineNameTextField.setText(silnik.getProducent() + " " + silnik.getModel());
        enginePriceTextField.setText(silnik.getCena() + " zł");
        engineWeightTextField.setText(silnik.getWaga() + " kg");
        rpmTextField.setText(silnik.getObroty() + " RPM");

        // Sprzęgło
        Sprzeglo sprzeglo = skrzynia.getSprzeglo();
        clutchNameTextField.setText(sprzeglo.getProducent() + " " + sprzeglo.getModel());
        clutchPriceTextField.setText(sprzeglo.getCena() + " zł");
        clutchWeightTextField.setText(sprzeglo.getWaga() + " kg");
        clutchStateTextField.setText(sprzeglo.isStanSprzegla() ? "Wciśnięte" : "Zwolnione");

        // Pozycja ikony na mapie
        carImageView.setLayoutX(aktualnySamochod.getAktPozycja().getX());
        carImageView.setLayoutY(aktualnySamochod.getAktPozycja().getY());
    }

    private void pokazBlad(String tresc) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Uwaga");
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }
}