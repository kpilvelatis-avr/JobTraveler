package JobTraveler;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class JobTraveler extends Application{

	private static final String SOURCE_CSV_PATH = "C:\\JobTraveler\\JobTravelerDay.csv";
    private static final String DESTINATION_CSV_PATH = "C:\\JobTraveler\\JobTraveler.csv";
    private static final String WEEKLY_CSV_PATH = "C:\\JobTraveler\\JobTravelerWeekly.csv";

    // SMTP configuration below are for Gmail.
    // Change them if you use Outlook or a company mail server.
    private static final String SMTP_HOST = "smtp-relay.gmail.com";
    private static final String SMTP_PORT = "25";//587 didn't work 465 didn't work either

    // Set these as Windows environment variables.
    private static final String EMAIL_USERNAME = System.getenv("AdvancedManufacturing@assabet.org");

    private static final String EMAIL_PASSWORD = System.getenv("ADVManf#2026");

    private static final String EMAIL_FROM = EMAIL_USERNAME;

    private static final String EMAIL_TO = "dsommerville@assabet.org";

    private ScheduledExecutorService weeklyEmailScheduler;
    int entriesMade=0;
    
	public static void main(String[] args) {
		launch();
		
		// Register a shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Application shutting down. Appending CSVs...");
            appendCsvFiles(SOURCE_CSV_PATH, DESTINATION_CSV_PATH);
            System.out.println("CSV appending complete.");
            try {
				Files.delete(Paths.get(SOURCE_CSV_PATH));
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }));
	}
	
	@Override
	public void start(Stage arg0) throws Exception {
				
		//title of application
		arg0.setTitle("Job Traveler");
		
		
		//set size of window as variables
		double WINDOW_WIDTH = 500;
		double WINDOW_HEIGHT = 200;
		
		//create our layout
		GridPane grid = new GridPane();
				
		//set up columns for the grid to use
		ColumnConstraints column1 = new ColumnConstraints();
	    column1.setPercentWidth(25);
	    ColumnConstraints column2 = new ColumnConstraints();
	    column2.setPercentWidth(25);
	    ColumnConstraints column3 = new ColumnConstraints();
	    column3.setPercentWidth(25);
	    ColumnConstraints column4 = new ColumnConstraints();
	    column4.setPercentWidth(25);
	    grid.getColumnConstraints().addAll(column1, column2, column3, column4);

		//set up display label so the user knows what to enter
		Label Operation = new Label("Operation");
		Label studentId = new Label("Student Id");
		Label partNumber = new Label("Part Number");
		Label Frame = new Label("Frameworks");
		Label Machine = new Label("Machine");
		Label MachineNumber = new Label("Machine Number");
		
		//add labels to the columns for display
		grid.add(studentId, 0, 1);
		grid.add(partNumber, 2, 1);
		grid.add(Operation, 0, 2);
		grid.add(Frame, 2, 2);
		grid.add(Machine, 0, 3);
		grid.add(MachineNumber, 2, 3);
		
		//create fields for data to be entered
		TextField Id = new TextField();
		TextField part = new TextField();
		TextField OperationChoices = new TextField();
		TextField FW = new TextField();
		
		//make Id, FW, and OperationChoices scanner input only
		makeScannerOnly(Id);
		makeScannerOnly(OperationChoices);
		makeScannerOnly(FW);
		
		//make part remove spaces when typed
		part.setTextFormatter(new TextFormatter<String>(change -> {
		    change.setText(change.getText().replace(" ", ""));
		    return change;
		}));
		
		ChoiceBox<String> machineType = new ChoiceBox<>();
		machineType.getItems().addAll("HL","HM","TL","TM","UL", "DT", "CMM");
		ChoiceBox<Integer> machine = new ChoiceBox<>();
		RadioButton inButton = new RadioButton("in");
		RadioButton outButton = new RadioButton("out");
		ToggleGroup buttons = new ToggleGroup();
		inButton.setToggleGroup(buttons);
		outButton.setToggleGroup(buttons);
		
		//add fields to the columns for display
		grid.add(inButton, 0, 0);
		grid.add(outButton, 1, 0);
		grid.add(Id, 1, 1);
		grid.add(part, 3, 1);
		grid.add(OperationChoices, 1, 2);
		grid.add(FW, 3, 2);
		grid.add(machineType, 1, 3);
		grid.add(machine, 3, 3);
		
		//create the submit button
		Button submit = new Button("Submit");
		
		// Listen for Machine Type selection changes
		machineType.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
		    machine.getItems().clear();  // remove old values

		    if (newVal == null) return;

		    switch (newVal) {
		        case "HL":
		            machine.getItems().addAll(1,2,3,4,5);
		            break;

		        case "HM":
		            machine.getItems().addAll(1, 2, 3, 4, 5);
		            break;

		        case "TL":
		            machine.getItems().addAll(1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16);
		            break;

		        case "TM":
		            machine.getItems().addAll(1,2,3,4,5,6,7,8);
		            break;

		        case "UL":
		            machine.getItems().addAll(1,2,3);
		            break;
		            
		        case "DT":
		            machine.getItems().addAll(1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16);
		            break;
		        case "CMM":
		            machine.getItems().addAll(1);
		            break;
		    }
		});
		
		//Listen for out radioButton
		outButton.setOnAction(e -> {Frame.setVisible(false); Frame.setManaged(false); FW.setVisible(false); FW.setManaged(false);});
		
		//Listener for in radioButton
		inButton.setOnAction(e -> {Frame.setVisible(true); Frame.setManaged(true); FW.setVisible(true); FW.setManaged(true);});
		
		//set button action
		submit.setOnAction(new EventHandler<ActionEvent>() {
		@Override
	    public void handle(ActionEvent e) {
			RadioButton selectedButton = (RadioButton) buttons.getSelectedToggle();
			 // 1. Validate TextFields (Check if empty)
		    if (selectedButton.getText().equalsIgnoreCase("in") && (Id.getText().trim().isEmpty() || 
		        part.getText().trim().isEmpty() || 
		        OperationChoices.getText().trim().isEmpty() || 
		        FW.getText().trim().isEmpty())) {
		        
		        showAlert("Validation Error", "All text fields are required.");
		        return; // Stops the rest of the code from running
		    }
		    
		    if (selectedButton.getText().equalsIgnoreCase("out") && (Id.getText().trim().isEmpty() || 
			        part.getText().trim().isEmpty() || 
			        OperationChoices.getText().trim().isEmpty())) {
			        
			        showAlert("Validation Error", "All text fields are required.");
			        return; // Stops the rest of the code from running
			    }

		    // 2. Validate ChoiceBoxes (Check if anything is selected)
		    if (machineType.getValue() == null || machine.getValue() == null) {
		        showAlert("Validation Error", "Please select a machine type and machine number.");
		        return; 
		    }

		    // 3. Validate RadioButtons (Check if a toggle is selected)
		    if (buttons.getSelectedToggle() == null) {
		        showAlert("Validation Error", "Please select either 'in' or 'out'.");
		        return; 
		    }
		    
	    	File file = new File(SOURCE_CSV_PATH);
				    	
				    	
	    	//if we cannot find the file create the file
	    	if (!file.exists())
	    	{
	    		try (BufferedWriter writer = new BufferedWriter(new FileWriter(SOURCE_CSV_PATH))) {
	    			// Write the header
	    			PrintWriter printWriter = new PrintWriter(writer);
	    			//writer.write("Time in,Time out,Student id #,Part #,Operation,Frameworks,Machine number");
	    			printWriter.println(String.join(",", "Time in,Time out,Student id #,Part #,Operation,Frameworks,Machine,Machine number"));
	    			printWriter.close();
	    			writer.close();
	    		}
	    		catch (IOException error) {
	    			System.err.println("Error creating CSV file: " + error.getMessage());
	    		}
	    	}
				    	
				    	
	    	//get the current date and time
	    	LocalDateTime myDateObj = LocalDateTime.now();

	    	//format the date and time to something nice to look at 
	        DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
	        String formattedDate = myDateObj.format(myFormatObj);
	        //get selected radio button
	        
			
	        if(buttons.getSelectedToggle()!= null)
	        {
	        	//check if this is the first entry of the day
	        	if(entriesMade==0 && (selectedButton.getText().equalsIgnoreCase("in")))
	        	{
	        		//create the new line of data for new scan
	        		String newLine = formattedDate + "," + "                   " + ","  + Id.getText() + "," + part.getText()  + "," + OperationChoices.getText()  + "," + FW.getText()  + "," + machineType.getValue() + "," + machine.getValue(); 

	        		try (FileWriter writer = new FileWriter(SOURCE_CSV_PATH, true)) { // true for append mode
	        			PrintWriter printWriter = new PrintWriter(writer);
	        			printWriter.println(String.join(",", newLine));
	        			System.out.println("Data appended successfully to " + SOURCE_CSV_PATH);
	        			entriesMade++;
	        			printWriter.close();
	        			writer.close();
		            
	        		} catch (IOException error) {
	        			System.err.println("Error appending to CSV file: " + error.getMessage());
	        		}
	        	}
	        	else if((selectedButton.getText().equalsIgnoreCase("in")))
	        	{
	        		String newLine = "                   " + ","  + Id.getText() + "," + part.getText()  + "," + OperationChoices.getText()  + "," + FW.getText()  + "," + machineType.getValue() + "," + machine.getValue();
	        		try (FileWriter writer = new FileWriter(SOURCE_CSV_PATH, true)) { // true for append mode
    					PrintWriter printWriter = new PrintWriter(writer);
    					newLine = formattedDate + ","  + newLine;
    					printWriter.println(String.join(",", newLine));
    					System.out.println("Data appended successfully to " + SOURCE_CSV_PATH);
    					entriesMade++;
    					printWriter.close();
    					writer.close();
    				} catch (IOException error) {
    					System.err.println("Error appending to CSV file: " + error.getMessage());
    				}
	        	}
	        	else if(selectedButton.getText().equalsIgnoreCase("out"))//else we have entries to check for
	        	{
	        		try (BufferedReader br = new BufferedReader(new FileReader(SOURCE_CSV_PATH))) {
	        			String line;
	        			int lineNumber = 0;
	        			String newLine = "                   " + ","  + Id.getText() + "," + part.getText()  + "," + OperationChoices.getText()  + "," + FW.getText()  + "," + machineType.getValue() + "," + machine.getValue();
	        			boolean match=false;
	        			while ((line = br.readLine()) != null && match == false) 
	        			{ 
	        				//Check if the entire line (row) matches the target string
	        				 String[] columns = line.split(",", -1);

	        			        // Make sure this is a valid row
	        			        if (columns.length >= 8) 
	        			        {

	        			            /*
	        			             * CSV columns:
	        			             *
	        			             * 0 = Time in
	        			             * 1 = Time out
	        			             * 2 = Student ID
	        			             * 3 = Part #
	        			             * 4 = Operation
	        			             * 5 = Frameworks  <-- SKIP THIS
	        			             * 6 = Machine
	        			             * 7 = Machine number
	        			             */

	        			            boolean rowMatches =
	        			                    columns[2].trim().equalsIgnoreCase(Id.getText().trim())
	        			                    && columns[3].trim().equalsIgnoreCase(part.getText().trim())
	        			                    && columns[4].trim().equalsIgnoreCase(OperationChoices.getText().trim())
	        			                    && columns[6].trim().equalsIgnoreCase(machineType.getValue().toString().trim())
	        			                    && columns[7].trim().equalsIgnoreCase(machine.getValue().toString().trim());

	        			            if (rowMatches) 
	        			            {
	        			                match = true;

	        			                // Update ONLY Time Out
	        			                columns[1] = formattedDate;

	        			                // Rebuild the row
	        			                newLine = String.join(",", columns);

	        			                // Update the temp/recovery file
	        			                replaceRow(lineNumber, newLine);
	        			            }
	        			        }
	        				lineNumber++;
	        			}
	        			br.close();
	        			//no match was found
	        			if(match==false)
	        			{
	        				try (FileWriter writer = new FileWriter(SOURCE_CSV_PATH, true)) { // true for append mode
	        					PrintWriter printWriter = new PrintWriter(writer);
	        					newLine = newLine.replaceFirst("^\\s*,", "");
	        					newLine ="                   " + "," + formattedDate + "," + Id.getText() + "," + part.getText()  + "," + OperationChoices.getText()  + "," + FW.getText()  + "," + machineType.getValue() + "," + machine.getValue();
	        					printWriter.println(String.join(",", newLine));
	        					System.out.println("Data appended successfully to " + SOURCE_CSV_PATH);
	        					entriesMade++;
	        					printWriter.close();
	        					writer.close();
	        				} catch (IOException error) {
	        					System.err.println("Error appending to CSV file: " + error.getMessage());
	        				}
	        			}
	        			else
	        			{
	        				Path originalFilePath = Paths.get(SOURCE_CSV_PATH);
	        				Path tempFilePath = Paths.get(SOURCE_CSV_PATH + ".tmp");
	                     
	        				// Replace the original file with the temporary file
	        				Files.delete(originalFilePath);
	        				Files.move(tempFilePath, originalFilePath);
	        			}
	        		} catch (IOException e1) {
	        			System.err.println("Error reading CSV file: " + e1.getMessage());
	        		}
	        	}
	        }
	        else
	        {
	        	//create an error message for when in or out has not been selected
	        	 Alert alert = new Alert(AlertType.ERROR);
	        	 
	        	 //tell the user what went wrong
	        	 alert.setTitle("Selection Required");
	        	 alert.setHeaderText("Missing Form Input");
	        	 alert.setContentText("Please select in or out.");
	        	 
	        	 //force user to acknowledge pop up
	        	 alert.showAndWait();
	        }

	        //reset the display
	        Id.setText("");
	        part.setText("");
	        FW.setText("");
	        machineType.getSelectionModel().clearSelection();
	        machine.getSelectionModel().clearSelection();
	        OperationChoices.setText("");
	    }

		private void showAlert(String title, String message) {
			// TODO Auto-generated method stub
			Alert alert = new Alert(Alert.AlertType.ERROR);
		    alert.setTitle(title);
		    alert.setHeaderText(null);
		    alert.setContentText(message);
		    alert.showAndWait();
		}
		});
		
		//add the submit button to the display
		grid.add(submit, 0, 4,2,2);
				
		//format grid
		grid.setAlignment(Pos.CENTER);
		grid.setVgap(10);
		GridPane.setMargin(studentId, new Insets(0, 0, 0, 10));
		GridPane.setMargin(Operation, new Insets(0, 0, 0, 10));
		GridPane.setMargin(Machine, new Insets(0, 0, 0, 10));
		GridPane.setMargin(partNumber, new Insets(0, 0, 0, 10));
		GridPane.setMargin(submit, new Insets(0, 0, 0, 10));
		GridPane.setMargin(Frame, new Insets(0, 0, 0, 10));
		GridPane.setMargin(part, new Insets(0, 10, 0, 0));
		GridPane.setMargin(FW, new Insets(0, 10, 0, 0));
		GridPane.setMargin(MachineNumber, new Insets(0, 10, 0, 0));
		
					
		//create scene with layout
		Scene scene = new Scene(grid, WINDOW_WIDTH, WINDOW_HEIGHT);
				
		//add scene to stage
		arg0.setScene(scene);
			
		//display the window to the user
		arg0.show();
		
		// Start the weekly email scheduler in this same application.
		scheduleWeeklyEmail();
	}
	
	@Override
	public void stop() {
	    if (weeklyEmailScheduler != null) {
	        weeklyEmailScheduler.shutdown();
	    }
	}
	
	private void makeScannerOnly(TextField field) {
		// TODO Auto-generated method stub
		final String SCANNER_PREFIX = "$";
	    final boolean[] scannerActive = {false};

	    field.addEventFilter(KeyEvent.KEY_TYPED, event -> {

	        String character = event.getCharacter();

	        // Scanner prefix
	        if (character.equals(SCANNER_PREFIX)) {
	            scannerActive[0] = true;

	            // Do not put $ into the TextField
	            event.consume();

	            return;
	        }

	        // Block normal keyboard typing
	        if (!scannerActive[0]) {
	            event.consume();
	        }
	    });

	    field.addEventFilter(KeyEvent.KEY_PRESSED, event -> {

	        // Scanner is finished when it sends Tab
	        if (event.getCode() == KeyCode.TAB) {

	            if (scannerActive[0]) {
	                scannerActive[0] = false;
	            }

	            // IMPORTANT:
	            // Do NOT consume Tab.
	            // This allows Tab to move to the next field.
	            return;
	        }

	        // Allow Backspace and Delete
	        if (event.getCode() == KeyCode.BACK_SPACE ||
	            event.getCode() == KeyCode.DELETE) {

	            return;
	        }
	        
	        // Block keyboard editing when scanner is not active
	        if (!scannerActive[0]) {
	            event.consume();
	        }
	    });
	}

	private static void appendCsvFiles(String sourceFilePath, String destinationFilePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFilePath));
             BufferedWriter writer = new BufferedWriter(new FileWriter(destinationFilePath, true))) { // 'true' for append mode

            String line;
            boolean firstLine = true; // To skip header of source if destination already has one

            while ((line = reader.readLine()) != null) {
                // Optionally skip the header of the source CSV if the destination already has one
                // This assumes the destination CSV already has a compatible header.
                if (firstLine && Files.size(Paths.get(destinationFilePath)) > 0) {
                    firstLine = false;
                    continue;
                }
                writer.newLine(); // Add a new line before appending the new content
                writer.write(line);
            }
            
        } catch (IOException e) {
            System.err.println("Error appending CSV files: " + e.getMessage());
        }
    }

	public static void replaceRow(int rowNumberToReplace, String newRowContent) throws IOException {
        Path originalFilePath = Paths.get(SOURCE_CSV_PATH);
        Path tempFilePath = Paths.get(SOURCE_CSV_PATH + ".tmp");

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(originalFilePath.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            reader.close();
        }

        // Adjust for 0-based indexing if your rowNumberToReplace is 1-based
        if (rowNumberToReplace >= 0 && rowNumberToReplace < lines.size()) {
            lines.set(rowNumberToReplace, newRowContent);
        } else {
            System.err.println("Invalid row number: " + rowNumberToReplace);
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFilePath.toFile()))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            writer.close();
        }

    }
	// Schedule the email for the next Friday at 3:00 PM.
	private void scheduleWeeklyEmail() {
	    weeklyEmailScheduler =
	            Executors.newSingleThreadScheduledExecutor(r -> {
	                Thread t = new Thread(r, "Weekly-CSV-Email");
	                t.setDaemon(true);
	                return t;
	            });

	    scheduleNextFriday();
	}

	private void scheduleNextFriday() {
	    LocalDateTime now = LocalDateTime.now();

	    LocalDate nextFriday = now.toLocalDate()
	            .with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));

	    LocalDateTime nextRun =
	            LocalDateTime.of(nextFriday, LocalTime.of(15, 0));

	    // If Friday at 3 PM has already passed, wait until next Friday.
	    if (!nextRun.isAfter(now)) {
	        nextRun = nextRun.plusWeeks(1);
	    }

	    long delayMillis = java.time.Duration.between(
	            now, nextRun).toMillis();

	    weeklyEmailScheduler.schedule(() -> {
	        try {
	            sendWeeklyCsvEmail();
	        } catch (Exception e) {
	            System.err.println("Weekly email failed: "
	                    + e.getMessage());
	            e.printStackTrace();
	        } finally {
	            // Calculate the next Friday using the local clock.
	            if (!weeklyEmailScheduler.isShutdown()) {
	                scheduleNextFriday();
	            }
	        }
	    }, delayMillis, TimeUnit.MILLISECONDS);

	    System.out.println("Next weekly email scheduled for: "
	            + nextRun);
	}

	private void sendWeeklyCsvEmail()
	        throws IOException, MessagingException {

	    if (EMAIL_USERNAME == null || EMAIL_USERNAME.isBlank()
	            || EMAIL_PASSWORD == null || EMAIL_PASSWORD.isBlank()) {
	        throw new IllegalStateException(
	                "Set JOBTRAVELER_EMAIL and "
	                + "JOBTRAVELER_EMAIL_PASSWORD first.");
	    }

	    if (EMAIL_TO == null || EMAIL_TO.isBlank()
	            || EMAIL_TO.equals("recipient@example.com")) {
	        throw new IllegalStateException(
	                "Configure the recipient email address.");
	    }

	    File weeklyCsv = createWeeklyCsv();

	    Properties props = new Properties();
	    props.put("mail.smtp.host", SMTP_HOST);
	    props.put("mail.smtp.port", SMTP_PORT);
	    props.put("mail.smtp.auth", "true");
	    props.put("mail.smtp.starttls.enable", "true");
	    props.put("mail.smtp.starttls.required", "true");
	    props.put("mail.smtp.connectiontimeout", "15000");
	    props.put("mail.smtp.timeout", "15000");
	    props.put("mail.smtp.writetimeout", "15000");

	    Session session = Session.getInstance(props,
	            new Authenticator() {
	                @Override
	                protected PasswordAuthentication
	                        getPasswordAuthentication() {
	                    return new PasswordAuthentication(
	                            EMAIL_USERNAME, EMAIL_PASSWORD);
	                }
	            });

	    MimeMessage message = new MimeMessage(session);

	    message.setFrom(new InternetAddress(EMAIL_FROM));
	    message.setRecipients(
	            Message.RecipientType.TO,
	            InternetAddress.parse(EMAIL_TO));

	    message.setSubject(
	            "Weekly Job Traveler Report - "
	            + LocalDate.now());

	    // Email body.
	    MimeBodyPart textPart = new MimeBodyPart();
	    textPart.setText(
	            "Attached is the weekly Job Traveler CSV report.",
	            "UTF-8");

	    // CSV attachment.
	    MimeBodyPart attachmentPart = new MimeBodyPart();
	    attachmentPart.attachFile(weeklyCsv);
	    attachmentPart.setFileName("JobTravelerWeekly.csv");

	    MimeMultipart multipart = new MimeMultipart();
	    multipart.addBodyPart(textPart);
	    multipart.addBodyPart(attachmentPart);

	    message.setContent(multipart);

	    Transport.send(message);

	    System.out.println(
	            "Weekly Job Traveler email sent successfully to "
	            + EMAIL_TO);
	}

	// Build a CSV containing only records from the current workweek.
	private File createWeeklyCsv() throws IOException {

	    Path source = Paths.get(DESTINATION_CSV_PATH);
	    Path weekly = Paths.get(WEEKLY_CSV_PATH);

	    if (!Files.exists(source)) {
	        throw new IOException(
	                "Source CSV does not exist: " + source);
	    }

	    LocalDate today = LocalDate.now();

	    LocalDate monday = today.with(
	            TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

	    LocalDateTime weekStart = monday.atStartOfDay();
	    LocalDateTime cutoff = LocalDateTime.now();

	    List<String> lines = Files.readAllLines(
	            source, StandardCharsets.UTF_8);

	    if (lines.isEmpty()) {
	        throw new IOException("Source CSV is empty.");
	    }

	    List<String> weeklyLines = new ArrayList<>();

	    // Preserve the original CSV header.
	    weeklyLines.add(lines.get(0));

	    DateTimeFormatter formatter =
	            DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");

	    for (int i = 1; i < lines.size(); i++) {
	        String line = lines.get(i);

	        if (line.trim().isEmpty()) {
	            continue;
	        }

	        // Your existing CSV stores Time in in column zero.
	        String[] columns = line.split(",", -1);

	        if (columns.length < 8) {
	            System.err.println(
	                    "Skipping malformed CSV row " + (i + 1));
	            continue;
	        }

	        String timeIn = columns[0].trim();

	        // Ignore rows without a valid Time in date.
	        try {
	            LocalDateTime recordTime =
	                    LocalDateTime.parse(timeIn, formatter);

	            if (!recordTime.isBefore(weekStart)
	                    && !recordTime.isAfter(cutoff)) {
	                weeklyLines.add(line);
	            }

	        } catch (java.time.format.DateTimeParseException e) {
	            System.err.println(
	                    "Skipping row with invalid date at line "
	                    + (i + 1) + ": " + timeIn);
	        }
	    }

	    Files.write(weekly, weeklyLines, StandardCharsets.UTF_8);

	    System.out.println("Weekly CSV created: " + weekly);
	    System.out.println("Weekly records: "
	            + (weeklyLines.size() - 1));

	    return weekly.toFile();
	}
}
