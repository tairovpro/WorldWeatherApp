/*Final Project of Mukhammed Mamatysaev
05/12/2024
CIT-244
PROBLEM STATEMENT:
Create an app that can show current temp of any city along the picture of it
*/
import Jwiki.Jwiki;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WorldWeatherApp extends Application {
    //Unique API key to access data from this particular website
    private static final String OPENWEATHERMAP_API_KEY = "YOUR API key"; 
    // The URL of the Website where we will be fetching data
    private static final String WEATHER_API_URL = "http://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=imperial";
    /**
     * The main method of the app, launches the JavaFX application.
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        launch();
    }
    /**
     * Start method of the JavaFX application, sets up the GUI.
     * @param stage The primary stage for the application where we can place a scene and panes.
     */
    @Override
    public void start(Stage stage) {
        //Set a border pane layout
        BorderPane pane = new BorderPane();
        //Set a vertical box layout with spacing
        VBox topBox = new VBox(10);
        // Set a label with the  text
        Label title = new Label("Search for any city and get a current temperature");
        //Set the desired font and size
        title.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        //Set the text letter color 
        title.setStyle("-fx-text-fill: white;");
        //Set the search text field
        TextField searchTF = new TextField();
        //Set the search button 
        Button searchButton = new Button("Discover");
        //Set the search button dimensions
        searchButton.setPrefWidth(100);
        //Set the button's style and color 
        searchButton.setStyle("-fx-text-fill: black;");
        //Sets on action the button we just created
        searchButton.setOnAction((e) -> {
            setTitleAndImage(searchTF.getText(), title, pane);
            searchTF.clear();
            searchTF.requestFocus();
        });
        searchButton.setOnKeyPressed((e) -> {
            if (e.getCode() == KeyCode.ENTER) {
                setTitleAndImage(searchTF.getText(), title, pane);
                searchTF.clear();
                searchTF.requestFocus();
            }
        });
        // Sets the nodes to vertical position
        topBox.getChildren().addAll(title, searchTF, searchButton);
        //Centers the box vertical 
        topBox.setAlignment(Pos.CENTER);
        // Sets the top region of the border pane layout
        pane.setTop(topBox);
        // Sets the scene on stage with the dimension so we can put the nodes
        Scene scene = new Scene(pane, 1000, 700);
        //Sets the scene background
        scene.getRoot().setStyle("-fx-background-color: black;");
        //Sets the scene to stage
        stage.setScene(scene);
        //Setting the title name
        stage.setTitle("World Weather App");
        //Prevents unnecessary window resizing
        stage.setResizable(false);
        //Makes it visiable since it's invisible by default
        stage.show();
    }
    /**
     * Sets the title and image for the city.
     * @param search The city to search for.
     * @param title The label for displaying the city name and temperature.
     * @param pane The BorderPane where the image will be displayed.
     */
    public static void setTitleAndImage(String search, Label title, BorderPane pane) {
        // Check if the Search TF is empty
        if (search.isEmpty()) {
            //if it's empty sending an error message 
            showAlert("Error", "Search field cannot be empty. Please enter a city name.");
            return;
        }
        //set the title label text to search query
        title.setText(search);
        try {
            // Attempts to gain tempurature of the given city
            double temperature = fetchTemperature(search);
            // Fetches the image of the given city
            ImageView imageView = getImage(search);
            //centers the image of the city
            pane.setCenter(imageView);
            // Replaces the previous title to temperature
            title.setText(search + " - Temperature: " + temperature + "°F");
            //throws an error message if there's something wrong with getching the data
        } catch (IOException e) {
            showAlert("Error", "Please, check the spelling. If you see this message second time, please enter anew city name " + e.getMessage());
        }
    }
     /**
     * Fetches the temperature for a given city using the OpenWeatherMap API.
     * @param city The city for which to fetch the temperature.
     * @return The temperature in Fahrenheit.
     * @throws IOException If there is an error fetching data from the API.
     */
    public static double fetchTemperature(String city) throws IOException {
        //That's URL to fetch the data from the website
        URL url = new URL(String.format(WEATHER_API_URL, city, OPENWEATHERMAP_API_KEY));
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        // reads the response from the API
        StringBuilder response = new StringBuilder();
        try (Scanner scanner = new Scanner(connection.getInputStream())) {
            while (scanner.hasNextLine()) {
                response.append(scanner.nextLine());
            }
        }
        // Gives back the  temperature fron the API  using regular expressions
        Pattern pattern = Pattern.compile("\"temp\":[0-9]*\\.?[0-9]+");
        Matcher matcher = pattern.matcher(response.toString());
        if (matcher.find()) {
            String tempString = matcher.group();
            return Double.parseDouble(tempString.split(":")[1]);
            //Throws an error message if the temperature is not found on the website 
        } else {
            throw new IOException("Temperature is not available at this time due to tecnical maintance ");
        }
    }
       /**
     * Retrieves an image related to the given search query.
     * @param search The search city name
     * @return An ImageView containing the image related to the search query.
     */
    public static ImageView getImage(String search) {
        String imageURL = "";
        // array of colors for drop shadow effect
        Color[] colors = {Color.WHITE, Color.BEIGE, Color.BURLYWOOD, Color.PINK};
        int random = (int) (Math.random() * colors.length);
        DropShadow ds = new DropShadow(500, colors[random]);
        // tries to obtain URL of the image related to the search
        try {
            Jwiki j = new Jwiki(search);
            imageURL = j.getImageURL();
            //Throws an error message if it was not found
        } catch (Exception e) {
            System.out.println("Search was not found");
        }
        //Size dimensions of the retriven picture of the city
        Image image = new Image(imageURL, 1000, 450, true, false);
        ImageView iv = new ImageView(image);
        // the drop shadow effect
        iv.setEffect(ds);
        //returns the imageView containing the Image
        return iv;
    }
    /**
     * Displays an alert dialog with the given title and message.
     * @param title The title of the alert.
     * @param message The message to display in the alert.
     */
    private static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
