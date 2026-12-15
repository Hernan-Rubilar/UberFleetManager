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
        cmbTipo.getItems().addAll("Auto", "Van", "Moto");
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

        CheckBox chkCascoExtra = new CheckBox("Casco Extra (+$1.000)");
        TextField txtCilindrada = new TextField("150");

        Runnable actualizarCamposTipo = () -> {
            String tipo = cmbTipo.getValue();
            boolean esAuto = "Auto".equals(tipo);
            boolean esVan = "Van".equals(tipo);
            boolean esMoto = "Moto".equals(tipo);

            chkAire.setDisable(!esAuto);
            txtMaletas.setDisable(!esAuto);
            chkPortaequipaje.setDisable(!esVan);
            txtSillas.setDisable(!esVan);
            chkCascoExtra.setDisable(!esMoto);
            txtCilindrada.setDisable(!esMoto);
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
                } else if ("Van".equals(cmbTipo.getValue())) {
                    String porta = chkPortaequipaje.isSelected() ? "si" : "no";
                    int sillas = Integer.parseInt(txtSillas.getText().trim());
                    viaje = new Van(codigo, dist, pasaj, tarifa, cond, porta, sillas);
                } else {
                    if (pasaj < 1 || pasaj > 2) {
                        throw new IllegalArgumentException("Una moto admite 1 o 2 pasajeros.");
                    }
                    int cilindrada = Integer.parseInt(txtCilindrada.getText().trim());
                    boolean cascoExtra = chkCascoExtra.isSelected() || pasaj == 2;
                    viaje = new Moto(codigo, dist, tarifa, cond, cascoExtra, cilindrada);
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

        Button btnNuevoCond = new Button("+");
        btnNuevoCond.setOnAction(ev -> abrirCrudConductores(cmbConductor));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Código (VJ-XXXX):"), txtCodigo, new Label("Tipo Vehículo:"), cmbTipo);
        grid.addRow(1, new Label("Conductor:"), new HBox(5, cmbConductor, btnNuevoCond), new Label("Distancia (km):"), txtDistancia);
        grid.addRow(2, new Label("Pasajeros:"), txtPasajeros, new Label("Tarifa Base/km:"), txtTarifa);
        grid.addRow(3, chkAire, new Label("Cant. Maletas:"), txtMaletas);
        grid.addRow(4, chkPortaequipaje, new Label("Sillas Infantiles:"), txtSillas);
        grid.addRow(5, chkCascoExtra, new Label("Cilindrada (cc):"), txtCilindrada);

        HBox botones = new HBox(10, btnRegistrar, btnAvanzarEstado, btnEliminar);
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

    private void abrirCrudConductores(ComboBox<Conductor> cmbConductorPrincipal) {
        Stage stage = new Stage();
        stage.setTitle("Gestión de Conductores (CRUD)");

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 12345678-9 (sin puntos)");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre completo");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Ej: +56912345678");

        ComboBox<String> cmbLicencia = new ComboBox<>();
        cmbLicencia.getItems().addAll("Clase A1", "Clase A2", "Clase A3", "Clase B", "Clase C");
        cmbLicencia.setValue("Clase B");

        TextField txtCalificacion = new TextField("5.0");

        TableView<Conductor> tablaCond = new TableView<>(flotaService.getListaConductores());
        TableColumn<Conductor, String> colRut = new TableColumn<>("RUT");
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        TableColumn<Conductor, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        TableColumn<Conductor, String> colTel = new TableColumn<>("Teléfono");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        TableColumn<Conductor, String> colLic = new TableColumn<>("Licencia");
        colLic.setCellValueFactory(new PropertyValueFactory<>("licenciaConducir"));
        TableColumn<Conductor, Double> colCal = new TableColumn<>("Calificación");
        colCal.setCellValueFactory(new PropertyValueFactory<>("calificacionPromedio"));
        tablaCond.getColumns().addAll(colRut, colNombre, colTel, colLic, colCal);

        tablaCond.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                txtRut.setText(sel.getRut().replace(".", ""));
                txtNombre.setText(sel.getNombre());
                txtTelefono.setText(sel.getTelefono());
                cmbLicencia.setValue(sel.getLicenciaConducir());
                txtCalificacion.setText(String.valueOf(sel.getCalificacionPromedio()));
            }
        });

        Button btnCrear = new Button("Registrar");
        btnCrear.setStyle("-fx-background-color: #2E7D32; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnEditar = new Button("Actualizar Seleccionado");
        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setStyle("-fx-background-color: #C62828; -fx-text-fill: white;");
        Button btnLimpiar = new Button("Limpiar");

        Runnable limpiar = () -> {
            txtRut.clear();
            txtNombre.clear();
            txtTelefono.clear();
            cmbLicencia.setValue("Clase B");
            txtCalificacion.setText("5.0");
            tablaCond.getSelectionModel().clearSelection();
        };

        btnLimpiar.setOnAction(e -> limpiar.run());

        btnCrear.setOnAction(e -> {
            try {
                double cal = Double.parseDouble(txtCalificacion.getText().trim());
                flotaService.registrarConductor(txtRut.getText(), txtNombre.getText(), txtTelefono.getText(), cmbLicencia.getValue(), cal);
                cmbConductorPrincipal.getSelectionModel().selectLast();
                limpiar.run();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Conductor registrado correctamente.");
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "La calificación debe ser un número válido (ej: 4.8).");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", ex.getMessage());
            }
        });

        btnEditar.setOnAction(e -> {
            Conductor sel = tablaCond.getSelectionModel().getSelectedItem();
            if (sel == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un conductor de la tabla para editar.");
                return;
            }
            try {
                double cal = Double.parseDouble(txtCalificacion.getText().trim());
                flotaService.actualizarConductor(sel, txtRut.getText(), txtNombre.getText(), txtTelefono.getText(), cmbLicencia.getValue(), cal);
                tablaCond.refresh();
                limpiar.run();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Conductor actualizado.");
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "La calificación debe ser un número válido.");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", ex.getMessage());
            }
        });

        btnEliminar.setOnAction(e -> {
            Conductor sel = tablaCond.getSelectionModel().getSelectedItem();
            if (sel == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un conductor de la tabla para eliminar.");
                return;
            }
            try {
                flotaService.eliminarConductor(sel);
                limpiar.run();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Conductor eliminado.");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.WARNING, "No permitido", ex.getMessage());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("RUT (sin puntos):"), txtRut, new Label("Nombre:"), txtNombre);
        form.addRow(1, new Label("Teléfono:"), txtTelefono, new Label("Licencia:"), cmbLicencia);
        form.addRow(2, new Label("Calificación:"), txtCalificacion);

        HBox acciones = new HBox(10, btnCrear, btnEditar, btnEliminar, btnLimpiar);
        VBox layout = new VBox(12, new Label("Administración de Conductores"), form, acciones, tablaCond);
        layout.setPadding(new Insets(15));

        stage.setScene(new Scene(layout, 700, 460));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}