package application;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import modelo.*;
import servicio.FlotaService;

public class MainApp extends Application {

    private final FlotaService flotaService = new FlotaService();

    @Override
    public void start(Stage primaryStage) {
        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("VJ-0001");

        ComboBox<String> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll("Auto", "Van");
        cmbTipo.setValue("Auto");

        ComboBox<Conductor> cmbConductor = new ComboBox<>(flotaService.getListaConductores());
        cmbConductor.getSelectionModel().selectFirst();

        TextField txtDistancia = new TextField();
        txtDistancia.setPromptText("Ej: 12.5");

        TextField txtPasajeros = new TextField();
        txtPasajeros.setPromptText("Ej: 4");

        TextField txtTarifa = new TextField();
        txtTarifa.setPromptText("Ej: 800");

        CheckBox chkAire = new CheckBox("Aire Acondicionado (+$15.000)");
        TextField txtMaletas = new TextField("0");

        CheckBox chkPortaequipaje = new CheckBox("Portaequipaje (+$12.000)");
        TextField txtSillas = new TextField("0");

        Runnable actualizarCamposTipo = () -> {
            boolean esAuto = "Auto".equals(cmbTipo.getValue());
            chkAire.setDisable(!esAuto);
            txtMaletas.setDisable(!esAuto);
            chkPortaequipaje.setDisable(esAuto);
            txtSillas.setDisable(esAuto);
        };
        cmbTipo.setOnAction(e -> actualizarCamposTipo.run());
        actualizarCamposTipo.run();

        Button btnRegistrar = new Button("Registrar Viaje");
        btnRegistrar.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnAvanzarEstado = new Button("Avanzar Estado Seleccionado");

        Button btnEliminar = new Button("Eliminar Seleccionado");
        btnEliminar.setStyle("-fx-background-color: #C62828; -fx-text-fill: white; -fx-font-weight: bold;");

        TableView<Viaje> tabla = new TableView<>(flotaService.getListaViajes());

        TableColumn<Viaje, String> colCod = new TableColumn<>("Código");
        colCod.setCellValueFactory(new PropertyValueFactory<>("codigoViaje"));

        TableColumn<Viaje, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoVehiculo"));

        TableColumn<Viaje, String> colCond = new TableColumn<>("Conductor");
        colCond.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getConductor().getNombre()));

        TableColumn<Viaje, Double> colDist = new TableColumn<>("Km");
        colDist.setCellValueFactory(new PropertyValueFactory<>("distanciaKm"));

        TableColumn<Viaje, EstadoViaje> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        TableColumn<Viaje, Double> colValor = new TableColumn<>("Valor Estimado ($)");
        colValor.setCellValueFactory(new PropertyValueFactory<>("valorEstimado"));

        TableColumn<Viaje, String> colExtra = new TableColumn<>("Carga Extra");
        colExtra.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof ConCargaAdicional) {
                ConCargaAdicional carga = (ConCargaAdicional) cell.getValue();
                return new SimpleStringProperty(carga.tieneCargaExtra() ? "Sí" : "No");
            }
            return new SimpleStringProperty("N/A");
        });

        tabla.getColumns().addAll(colCod, colTipo, colCond, colDist, colEstado, colValor, colExtra);

        btnRegistrar.setOnAction(e -> {
            try {
                String codigo = txtCodigo.getText().trim();
                Conductor cond = cmbConductor.getValue();
                double dist = Double.parseDouble(txtDistancia.getText().trim());
                int pasaj = Integer.parseInt(txtPasajeros.getText().trim());
                double tarifa = Double.parseDouble(txtTarifa.getText().trim());

                Viaje viaje;
                if ("Auto".equals(cmbTipo.getValue())) {
                    String aire = chkAire.isSelected() ? "si" : "no";
                    int maletas = Integer.parseInt(txtMaletas.getText().trim());
                    viaje = new Auto(codigo, dist, pasaj, tarifa, cond, aire, maletas);
                } else {
                    String porta = chkPortaequipaje.isSelected() ? "si" : "no";
                    int sillas = Integer.parseInt(txtSillas.getText().trim());
                    viaje = new Van(codigo, dist, pasaj, tarifa, cond, porta, sillas);
                }

                flotaService.registrarViaje(viaje);
                txtCodigo.clear();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Viaje registrado correctamente.");

            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de datos", "Revisa que los campos numéricos tengan valores válidos.");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", ex.getMessage());
            }
        });

        btnAvanzarEstado.setOnAction(e -> {
            Viaje seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado != null) {
                try {
                    seleccionado.avanzarEstado();
                    boolean actualizado = flotaService.actualizarViaje(seleccionado);
                    if (actualizado) {
                        tabla.refresh();
                        mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado",
                                "Nuevo estado: " + seleccionado.getEstado());
                    } else {
                        mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios",
                                "No se pudo actualizar el viaje en la base de datos.");
                    }
                } catch (Exception ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error en BD",
                            "No se pudo guardar el estado en MySQL: " + ex.getMessage());
                }
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un viaje de la tabla primero.");
            }
        });
        btnEliminar.setOnAction(e -> {
            Viaje seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado != null) {
                try {
                    String codigo = seleccionado.getCodigoViaje();
                    boolean eliminado = flotaService.eliminarViaje(codigo);
                    if (eliminado) {
                        tabla.refresh();
                        mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado",
                                "Viaje " + codigo + " eliminado correctamente.");
                    } else {
                        mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios",
                                "No se encontró el viaje en la base de datos.");
                    }
                } catch (Exception ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error en BD",
                            "No se pudo eliminar el viaje en MySQL: " + ex.getMessage());
                }
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un viaje de la tabla primero.");
            }
        });
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Código (VJ-XXXX):"), txtCodigo, new Label("Tipo Vehículo:"), cmbTipo);
        grid.addRow(1, new Label("Conductor:"), cmbConductor, new Label("Distancia (km):"), txtDistancia);
        grid.addRow(2, new Label("Pasajeros:"), txtPasajeros, new Label("Tarifa Base/km:"), txtTarifa);
        grid.addRow(3, chkAire, new Label("Cant. Maletas:"), txtMaletas);
        grid.addRow(4, chkPortaequipaje, new Label("Sillas Infantiles:"), txtSillas);

        HBox botones = new HBox(10, btnRegistrar, btnAvanzarEstado,btnEliminar);
        VBox root = new VBox(15, new Label("UberFleet Manager - Gestión de Flota"), grid, botones, tabla);
        root.setPadding(new Insets(15));

        primaryStage.setTitle("UberFleet Manager");
        primaryStage.setScene(new Scene(root, 820, 520));
        primaryStage.show();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}