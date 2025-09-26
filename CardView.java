package solitariogui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.animation.TranslateTransition;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.*;
import java.io.File;

/**
 *
 * @author Deniz
 */
public class CardView extends StackPane{
    private CartaInglesa carta;
    private static final String CARDS_FOLDER = "C:\\Users\\Deniz\\Documents\\Algoritmos\\SolitarioGUI\\src\\solitariogui\\Cartas\\Cartas\\";
    
    public CardView(String suit, String rank, boolean faceUp, CartaInglesa carta) {
        this.carta = carta;
        
        setPrefSize(100, 140);
        setMaxSize(100, 140);
        setMinSize(100, 140);
        
        Rectangle cardRect = new Rectangle(100, 140);
        cardRect.setArcWidth(12);
        cardRect.setArcHeight(12);
        cardRect.setStroke(Color.BLACK);
        cardRect.setStrokeWidth(2);
        
        if (faceUp) {
            cardRect.setFill(Color.TRANSPARENT);
            
            ImageView cardImage = loadCardImage(suit, rank);
            if (cardImage != null) {
                getChildren().addAll(cardRect, cardImage);
            } else {
                cardRect.setFill(Color.WHITE);
                createTextCard(cardRect, suit, rank);
            }
        } else {
            ImageView backImage = loadBackImage();
            if (backImage != null) {
                cardRect.setFill(Color.TRANSPARENT);
                getChildren().addAll(cardRect, backImage);
            } else {
                cardRect.setFill(Color.DARKBLUE);
                Label backLabel = new Label("🂠");
                backLabel.setStyle("-fx-font-size: 30; -fx-text-fill: lightblue;");
                getChildren().addAll(cardRect, backLabel);
            }
        }
        
        if (faceUp) {
            setOnMouseEntered(e -> {
                if (!getStyle().contains("dropshadow")) {
                    setScaleX(1.02);
                    setScaleY(1.02);
                }
            });
            
            setOnMouseExited(e -> {
                if (!getStyle().contains("dropshadow")) {
                    setScaleX(1.0);
                    setScaleY(1.0);
                }
            });
        }
    }
    
    private ImageView loadCardImage(String suit, String rank) {
        try {
            String fileName = getCardFileName(suit, rank);
            String imagePath = CARDS_FOLDER + fileName;
            
            
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                Image image = new Image(imageFile.toURI().toString());
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(100);
                imageView.setFitHeight(140);
                imageView.setPreserveRatio(true);
                return imageView;
            } else {
                
                File cardsFolder = new File(CARDS_FOLDER);
                if (cardsFolder.exists() && cardsFolder.isDirectory()) {
                    System.out.println("Archivos en la carpeta:");
                    File[] files = cardsFolder.listFiles();
                    if (files != null) {
                        for (File file : files) {
                            System.out.println("  - " + file.getName());
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private ImageView loadBackImage() {
        try {
            String imagePath = CARDS_FOLDER + "Volteada.png";
            
            
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                System.out.println("✓ Imagen del reverso encontrada");
                Image image = new Image(imageFile.toURI().toString());
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(100);
                imageView.setFitHeight(140);
                imageView.setPreserveRatio(true);
                return imageView;
            } else {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private String getCardFileName(String suit, String rank) {
        String suitName = getSuitName(suit);
        return rank + " " + suitName + ".png";
    }
    
    private String getSuitName(String suit) {
        switch (suit) {
            case "♠": return "de Espadas";
            case "♥": return "de Corazones"; 
            case "♦": return "de Diamantes";
            case "♣": return "de Treboles";
            default: return "de Espadas";
        }
    }
    
    
    private void createTextCard(Rectangle cardRect, String suit, String rank) {
        Color textColor = (suit.equals("♥") || suit.equals("♦")) ? Color.RED : Color.BLACK;
        
        VBox cardContent = new VBox();
        cardContent.setAlignment(Pos.CENTER);
        
        Label topLabel = new Label(rank);
        topLabel.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 14; -fx-font-weight: bold;");
        topLabel.setTextFill(textColor);
        
        Label suitLabel = new Label(suit);
        suitLabel.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 24; -fx-font-weight: bold;");
        suitLabel.setTextFill(textColor);
        
        Label bottomLabel = new Label(rank);
        bottomLabel.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 14; -fx-font-weight: bold;");
        bottomLabel.setTextFill(textColor);
        bottomLabel.setRotate(180);
        
        cardContent.getChildren().addAll(topLabel, suitLabel, bottomLabel);
        getChildren().addAll(cardRect, cardContent);
    }
    
    public CartaInglesa getCarta() { 
        return carta; 
    }
}
