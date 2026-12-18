package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class DodajSamochodController {

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private ComboBox<RodzajSilnika> engineComboBox;
    @FXML private ComboBox<RodzajSkrzyni> gearboxComboBox;
    @FXML private TextField maxSpeedTextField;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;

    private SamochodController mainController;

    @FXML
    public void initialize() {
        engineComboBox.getItems().addAll(RodzajSilnika.values());
        engineComboBox.getSelectionModel().selectFirst();

        gearboxComboBox.getItems().addAll(RodzajSkrzyni.values());
        gearboxComboBox.getSelectionModel().selectFirst();

        maxSpeedTextField.setText("240");
    }

    public void setMainController(SamochodController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void onConfirmButton() {
        String model = modelTextField.getText().trim();
        String nrRejest = registrationTextField.getText().trim();
        String vMaxText = maxSpeedTextField.getText().trim();

        if (model.isEmpty()) {
            pokazBlad("Podaj model samochodu!");
            return;
        }
        if (nrRejest.isEmpty()) {
            pokazBlad("Podaj numer rejestracyjny!");
            return;
        }
        if (mainController != null && mainController.nrRejestExists(nrRejest)) {
            pokazBlad("Samochod o tym numerze rejestracyjnym juz istnieje!");
            return;
        }

        double vMax;
        try {
            vMax = Double.parseDouble(vMaxText);
            if (vMax <= 0) {
                throw new NumberFormatException("Predkosc musi byc wieksza od zera");
            }
        } catch (NumberFormatException ex) {
            pokazBlad("Niepoprawna predkosc maksymalna!");
            return;
        }

        // Silnik i skrzynia pobieramy z enumów - kazdy samochod dostaje wlasne egzemplarze
        Silnik silnik = engineComboBox.getValue().utworz();
        SkrzyniaBiegow skrzynia = gearboxComboBox.getValue().utworz();

        Samochod nowy = new Samochod(
                silnik,
                skrzynia,
                new Pozycja(60, 60),
                nrRejest,
                model,
                vMax
        );

        mainController.dodajSamochod(nowy);
        ((Stage) confirmButton.getScene().getWindow()).close();
    }

    @FXML
    private void onCancelButton() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void pokazBlad(String tresc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Blad");
        alert.setHeaderText(null);
        alert.setContentText(tresc);
        alert.showAndWait();
    }
}
