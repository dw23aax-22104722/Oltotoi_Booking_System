package Oltotoi_Project;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;

public class Oltotoi_UI extends Application {

    private Stage primaryStage;
    private Scene loginScene;
    private Scene homeScene;
    private Scene roomsScene;
    private Scene viewBookingsScene;
    private TableView<Booking> bookingsTable;
    private Staff loggedInStaff;

    private Booking_System bookingSystem = new Booking_System();

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        loginScene = createLoginScene();
        homeScene = createHomeScene();
        roomsScene = createRoomsScene();
        viewBookingsScene = createViewBookingsScene();

        stage.setTitle("Oltotoi Booking System");
        stage.setWidth(1000);
        stage.setHeight(700);
        stage.setScene(loginScene);
        stage.show();
    }

    private Scene createLoginScene() {


        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color:black;");

        Label title = new Label("Staff Login");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setTextFill(Color.GOLD);

        TextField nameField = new TextField();
        nameField.setPromptText("Staff Name");
        nameField.setMaxWidth(250);

        TextField idField = new TextField();
        idField.setPromptText("Staff ID");
        idField.setMaxWidth(250);

        Button confirm = new Button("Login");

        confirm.setOnAction(e -> {

            if(nameField.getText().isBlank() || idField.getText().isBlank()){
                showAlert("Enter staff name and ID.");
                return;
            }

            try{
                int id = Integer.parseInt(idField.getText());

                Staff staff = bookingSystem.validateStaff(nameField.getText(), id);

                if(staff != null){
                    loggedInStaff = staff;
                    primaryStage.setScene(homeScene);
                } else {
                    showAlert("Invalid staff credentials.");
                }

            }catch(NumberFormatException ex){
                showAlert("Staff ID must be numeric.");
            }
        });

        // Form container
        VBox formBox = new VBox(15, nameField, idField, confirm);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(300);

        layout.getChildren().addAll(title, formBox);

        return new Scene(layout, 400, 300);
    }


    private Scene createHomeScene() {
        VBox layout = new VBox(25);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color:black;");

        ImageView logo = new ImageView(
                new Image(getClass().getResource("/Images/Oltotoi_logo.png").toExternalForm())
        );
        logo.setFitWidth(160);
        logo.setPreserveRatio(true);

        Label title = new Label("OLTOTOI SUITES");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 40));
        title.setTextFill(Color.GOLD);

        Label tagline = new Label("Experience Serenity & Bliss");
        tagline.setFont(Font.font("Georgia", 20));
        tagline.setTextFill(Color.GOLD);

        Label desc = new Label(
                "At Oltotoi we are devoted to ensuring your stay is nothing short of unforgettable. "
                        + "Your comfort, well-being, and satisfaction are our highest priorities."
        );
        desc.setWrapText(true);
        desc.setMaxWidth(420);
        desc.setTextFill(Color.WHITE);
        desc.setFont(Font.font("Georgia", 18));

        ImageView hotel = new ImageView(
                new Image(getClass().getResource("/Images/Oltotoi_pic.png").toExternalForm())
        );
        hotel.setFitWidth(420);
        hotel.setPreserveRatio(true);

        HBox middle = new HBox(40, desc, hotel);
        middle.setAlignment(Pos.CENTER);

        Button book = new Button("BOOK NOW");
        book.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        book.setStyle("-fx-background-color:gold;-fx-text-fill:black;");
        book.setOnAction(e -> primaryStage.setScene(roomsScene));

        layout.getChildren().addAll(logo, title, tagline, middle, book);

        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);

        return new Scene(scroll);
    }


    private Scene createRoomsScene() {
        VBox container = new VBox(30);
        container.setPadding(new Insets(30));
        container.setStyle("-fx-background-color:black;");

        Button back = new Button("← Back");
        back.setOnAction(e -> primaryStage.setScene(homeScene));

        Button viewBookings = new Button("View Bookings");
        viewBookings.setOnAction(e -> {
            refreshBookingsTable();
            primaryStage.setScene(viewBookingsScene);
        });


        container.getChildren().add(viewBookings);

        container.getChildren().add(back);


        addRoomRow(container,101,"DELUXE","/Images/101_room.jpeg");
        addRoomRow(container,102,"SUPERIOR","/Images/102_room.jpeg");
        addRoomRow(container,103,"TWIN","/Images/103_room.jpeg");
        addRoomRow(container,104,"DELUXE","/Images/104_room.jpeg");
        addRoomRow(container,105,"DELUXE","/Images/105_room.jpeg");
        addRoomRow(container,106,"SUPERIOR","/Images/106_room.jpeg");
        addRoomRow(container,107,"DELUXE","/Images/107_room.jpeg");
        addRoomRow(container,108,"SUPERIOR","/Images/108_room.jpeg");
        addRoomRow(container,109,"TWIN","/Images/109_correct.jpeg");
        addRoomRow(container,110,"SUPERIOR","/Images/110_room.jpeg");

        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);

        return new Scene(scroll);
    }

    private void addRoomRow(VBox parent,int room,String type,String img){
        HBox row = new HBox(30);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(20));
        row.setStyle("-fx-background-color:#1a1a1a;-fx-background-radius:10;");

        ImageView image = new ImageView(
                new Image(getClass().getResource(img).toExternalForm())
        );
        image.setFitWidth(220);
        image.setPreserveRatio(true);

        Room r = bookingSystem.getRoomById(room);

        Booking b1 = new Booking(0,LocalDate.now(),LocalDate.now().plusDays(1),false,room);
        Booking b2 = new Booking(0,LocalDate.now(),LocalDate.now().plusDays(1),true,room);

        int noBreakfast = b1.getTotalPrice(r);
        int withBreakfast = b2.getTotalPrice(r);

        Label description = new Label(
                "ROOM "+room+" - "+type+
                        "\nKsh"+noBreakfast+" per night (No Breakfast)"+
                        "\nKsh"+withBreakfast+" per night (Breakfast Included)"
        );
        description.setTextFill(Color.WHITE);

        Button book = new Button("Book");
        book.setOnAction(e->primaryStage.setScene(createBookingScene(room)));

        Region spacer = new Region();
        HBox.setHgrow(spacer,Priority.ALWAYS);

        row.getChildren().addAll(image,description,spacer,book);
        parent.getChildren().add(row);
    }


    private Scene createBookingScene(int room){
        VBox formLayout = new VBox(20);
        formLayout.setPadding(new Insets(40));
        formLayout.setStyle("-fx-background-color:black;");
        formLayout.setAlignment(Pos.TOP_CENTER);
        formLayout.setMaxWidth(600);

        Button back = new Button("← Back");
        back.setOnAction(e -> primaryStage.setScene(roomsScene));

        Label formTitle = new Label("Fill in details below");
        formTitle.setTextFill(Color.GOLD);
        formTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 18));

        DatePicker checkIn = new DatePicker();
        DatePicker checkOut = new DatePicker();

        CheckBox breakfast = new CheckBox("Breakfast Included");
        breakfast.setTextFill(Color.WHITE);

        Label specialLabel = new Label("Special Requests (Optional)");
        specialLabel.setTextFill(Color.GOLD);

        TextArea specialRequest = new TextArea();
        specialRequest.setPromptText("Enter any special requests here...");
        specialRequest.setPrefRowCount(3);
        specialRequest.setWrapText(true);

        VBox guest1 = createGuestFields("Guest 1 (Required)");
        VBox guest2 = createGuestFields("Guest 2 (Optional)");

        Button confirm = new Button("Confirm Booking");

        confirm.setOnAction(e -> {
            if(checkIn.getValue()==null || checkOut.getValue()==null){
                showAlert("Select check-in and check-out.");
                return;
            }
            if(!checkOut.getValue().isAfter(checkIn.getValue())){
                showAlert("Check-out must be after check-in.");
                return;
            }
            if(!validateGuestFields(guest1,true)){
                showAlert("Guest 1 fields incomplete or invalid payment.");
                return;
            }
            if(!validateGuestFields(guest2,false)){
                showAlert("Guest 2 fields incomplete or invalid payment.");
                return;
            }
            if(loggedInStaff == null){
                showAlert("No staff logged in.");
                return;
            }

            Booking booking = bookingSystem.addBooking(
                    checkIn.getValue(),
                    checkOut.getValue(),
                    breakfast.isSelected(),
                    room,
                    loggedInStaff.getStaffID(),
                    specialRequest.getText().isBlank() ? null : specialRequest.getText()
            );

            if(booking==null){
                showAlert("Room unavailable or overlapping booking.");
                return;
            }

            Guest g1 = buildGuestFromFields(guest1);
            Guest g2 = buildGuestFromFields(guest2);

            if(!bookingSystem.addGuestsToBooking(booking.getBookingId(), g1, g2)){
                bookingSystem.deleteBooking(booking.getBookingId());
                showAlert("Guest validation failed (duplicate ID, ID/name mismatch, or invalid adult ID).");
                return;
            }

            showAlert("Booking Successful!");
            primaryStage.setScene(roomsScene);
        });

        formLayout.getChildren().addAll(
                back,
                formTitle,

                new Label("Check In"), checkIn,
                new Label("Check Out"), checkOut,


                new Separator(),

                guest1,

                new Separator(),

                guest2,

                breakfast,

                specialLabel,
                specialRequest,

                confirm
        );


        StackPane wrapper = new StackPane(formLayout);
        wrapper.setPadding(new Insets(20));
        wrapper.setStyle("-fx-background-color:black;");
        wrapper.setAlignment(Pos.TOP_CENTER);

        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:black;");

        return new Scene(scroll);
    }

    private Scene createViewBookingsScene() {

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color:black;");

        Button back = new Button("← Back");
        back.setOnAction(e -> primaryStage.setScene(roomsScene));

        Label title = new Label("All Bookings");
        title.setTextFill(Color.GOLD);
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));

        bookingsTable = new TableView<>();
        bookingsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getBookingId()
                ).asObject()
        );

        TableColumn<Booking, Integer> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getRoomId()
                ).asObject()
        );

        TableColumn<Booking, String> checkInCol = new TableColumn<>("Check In");
        checkInCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCheckIn().toString()
                )
        );

        TableColumn<Booking, String> checkOutCol = new TableColumn<>("Check Out");
        checkOutCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCheckOut().toString()
                )
        );

        TableColumn<Booking, Boolean> breakfastCol = new TableColumn<>("Breakfast");
        breakfastCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleBooleanProperty(
                        data.getValue().isBreakfast()
                )
        );

        TableColumn<Booking, String> pricePerNightCol = new TableColumn<>("Price / Night");

        pricePerNightCol.setCellValueFactory(data -> {
            Booking booking = data.getValue();
            Room room = bookingSystem.getRoomById(booking.getRoomId());

            int price = booking.getPricePerNight(room);

            return new javafx.beans.property.SimpleStringProperty("£" + price);
        });

        TableColumn<Booking, String> totalPriceCol = new TableColumn<>("Total Price");

        totalPriceCol.setCellValueFactory(data -> {
            Booking booking = data.getValue();
            Room room = bookingSystem.getRoomById(booking.getRoomId());

            int total = booking.getTotalPrice(room);

            return new javafx.beans.property.SimpleStringProperty("£" + total);
        });

        TableColumn<Booking, String> specialCol = new TableColumn<>("Special Request");
        specialCol.setMinWidth(300);

        specialCol.setCellValueFactory(data -> {
            String req = data.getValue().getSpecialRequest();
            return new javafx.beans.property.SimpleStringProperty(
                    req == null || req.isBlank() ? "-" : req
            );
        });

        TableColumn<Booking, Void> deleteCol = new TableColumn<>("Action");
        deleteCol.setMaxWidth(100);

        deleteCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setOnAction(event -> {
                    Booking booking = getTableView().getItems().get(getIndex());
                    bookingSystem.deleteBookingWithGuests(booking.getBookingId()); // fixed line
                    bookingsTable.getItems().remove(booking);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });

        bookingsTable.getColumns().addAll(idCol, roomCol, checkInCol, checkOutCol, breakfastCol, pricePerNightCol, totalPriceCol, specialCol, deleteCol);

        refreshBookingsTable();

        layout.getChildren().addAll(back, title, bookingsTable);

        return new Scene(layout);
    }

    private void refreshBookingsTable() {
        bookingsTable.getItems().clear();
        bookingsTable.getItems().addAll(bookingSystem.getAllBookings());
    }


    private VBox createGuestFields(String title){
        VBox box = new VBox(10);
        box.setMaxWidth(450);

        Label label = new Label(title);
        label.setTextFill(Color.GOLD);

        TextField name = new TextField();
        name.setPromptText("Full Name");

        TextField id = new TextField();
        id.setPromptText("ID / Passport");

        TextField contact = new TextField();
        contact.setPromptText("Contact");

        TextField email = new TextField();
        email.setPromptText("Email");

        CheckBox childCheck = new CheckBox("Child / Other");
        childCheck.setTextFill(Color.WHITE);

        TextField age = new TextField();
        age.setPromptText("Age");

        TextField adultID = new TextField();
        adultID.setPromptText("Responsible Adult ID");

        TextField vehicleMake = new TextField();
        vehicleMake.setPromptText("Vehicle Make");

        TextField vehicleNumber = new TextField();
        vehicleNumber.setPromptText("Vehicle Number");

        TextField payment = new TextField();
        payment.setPromptText("Payment Method");

        age.setVisible(false);
        adultID.setVisible(false);

        vehicleMake.setVisible(true);
        vehicleNumber.setVisible(true);
        payment.setVisible(true);

        childCheck.setOnAction(e -> {
            boolean isChild = childCheck.isSelected();
            age.setVisible(isChild);
            adultID.setVisible(isChild);
            vehicleMake.setVisible(!isChild);
            vehicleNumber.setVisible(!isChild);
            payment.setVisible(!isChild);
        });

        box.getChildren().addAll(
                label,name,id,contact,email,
                childCheck,
                age,adultID,
                vehicleMake,vehicleNumber,payment
        );

        return box;
    }


    private boolean validateGuestFields(VBox box, boolean required){

        TextField name = (TextField) box.getChildren().get(1);
        TextField id = (TextField) box.getChildren().get(2);
        TextField contact = (TextField) box.getChildren().get(3);
        TextField email = (TextField) box.getChildren().get(4);
        CheckBox childCheck = (CheckBox) box.getChildren().get(5);
        TextField age = (TextField) box.getChildren().get(6);
        TextField adultID = (TextField) box.getChildren().get(7);
        TextField vehicleMake = (TextField) box.getChildren().get(8);
        TextField vehicleNumber = (TextField) box.getChildren().get(9);
        TextField payment = (TextField) box.getChildren().get(10);


        boolean allBlank =
                name.getText().isBlank() &&
                        id.getText().isBlank() &&
                        contact.getText().isBlank() &&
                        email.getText().isBlank() &&
                        age.getText().isBlank() &&
                        adultID.getText().isBlank() &&
                        vehicleMake.getText().isBlank() &&
                        vehicleNumber.getText().isBlank() &&
                        payment.getText().isBlank();

        if(allBlank) return !required;

        if(name.getText().isBlank())
            return false;



        if(id.getText().isBlank() || contact.getText().isBlank() || email.getText().isBlank())
            return false;

        if(childCheck.isSelected()){
            if(age.getText().isBlank() || adultID.getText().isBlank())
                return false;
        } else {

            if(payment.getText().isBlank())
                return false;


            String pay = payment.getText().trim();
            if(!pay.equalsIgnoreCase("Cash") && !pay.equalsIgnoreCase("Card")){
                return false;
            }
        }

        return true;
    }


    private Guest buildGuestFromFields(VBox box){
        TextField name = (TextField) box.getChildren().get(1);
        if(name.getText().isBlank()) return null;

        TextField id = (TextField) box.getChildren().get(2);
        TextField contact = (TextField) box.getChildren().get(3);
        TextField email = (TextField) box.getChildren().get(4);
        CheckBox childCheck = (CheckBox) box.getChildren().get(5);
        TextField age = (TextField) box.getChildren().get(6);
        TextField adultID = (TextField) box.getChildren().get(7);
        TextField vehicleMake = (TextField) box.getChildren().get(8);
        TextField vehicleNumber = (TextField) box.getChildren().get(9);
        TextField payment = (TextField) box.getChildren().get(10);

        try{
            if(childCheck.isSelected()){
                return new ChildGuest(
                        name.getText(),
                        id.getText(),
                        contact.getText(),
                        email.getText(),
                        Integer.parseInt(age.getText()),
                        adultID.getText()
                );
            } else {
                return new AdultGuest(
                        name.getText(),
                        id.getText(),
                        contact.getText(),
                        email.getText(),
                        vehicleMake.getText(),
                        vehicleNumber.getText(),
                        payment.getText()
                );
            }
        }catch(Exception e){
            return null;
        }
    }

    private void showAlert(String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args){
        java.util.logging.LogManager.getLogManager().reset();
        launch();
    }
}
