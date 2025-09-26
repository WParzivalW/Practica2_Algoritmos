package solitariogui;

import java.io.File;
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
import javafx.util.Duration;
import java.util.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 *
 * @author Deniz
 */
public class MiInterfazGrafica extends Application {
    
    private SolitaireGame solitaireGame;
    
    private static final int CARD_WIDTH = 100;
    private static final int CARD_HEIGHT = 160;
    
    private HBox topArea;
    private HBox foundationArea;
    private HBox tableauArea;
    
    private StackPane drawPileSlot;
    private StackPane wastePileSlot;
    private List<StackPane> foundationSlots;
    private List<Region> tableauColumns;
    
    private CardView selectedCard = null;
    private String sourceLocation = null;
    private int sourceTableauIndex = -1;
    
    private Label statusLabel;
    private Label gameInfoLabel;
    
    private Pila<Movimiento> pilaMovimientos;
    private Button undoButton;

    @Override
    public void start(Stage primaryStage) {
        solitaireGame = new SolitaireGame();
        pilaMovimientos = new Pila<>(100);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: #0e5c3e;");

        setupUI();
        setupMenuBar(root);

        VBox mainContent = new VBox(15);
        mainContent.getChildren().addAll(topArea, foundationArea, tableauArea);
        mainContent.setAlignment(Pos.CENTER);

        HBox buttonArea = new HBox(10);
        buttonArea.setAlignment(Pos.CENTER);

        undoButton = new Button("⟲ Deshacer");
        undoButton.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; " +
                           "-fx-font-weight: bold; -fx-border-radius: 5; " +
                           "-fx-padding: 10 20; -fx-font-size: 14;");
        undoButton.setOnAction(e -> deshacerMovimiento());
        undoButton.setDisable(true);

        Tooltip undoTooltip = new Tooltip("Deshacer último movimiento (Ctrl+Z)");
        undoButton.setTooltip(undoTooltip);

        buttonArea.getChildren().add(undoButton);

        VBox bottomContainer = new VBox(10);
        bottomContainer.getChildren().addAll(buttonArea, statusLabel, gameInfoLabel);
        bottomContainer.setAlignment(Pos.CENTER);

        root.setCenter(mainContent);
        root.setBottom(bottomContainer);

        Scene scene = new Scene(root, 1400, 950);

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.Z && event.isControlDown()) {
                deshacerMovimiento();
                event.consume();
            }
        });

        primaryStage.setTitle("Klondike Solitaire");
        primaryStage.setScene(scene);
        primaryStage.show();

        refreshDisplay();
        updateStatus("¡Bienvenido al Solitario Klondike!");
    }
    
    private void setupMenuBar(BorderPane root) {
        MenuBar menuBar = new MenuBar();
        
        Menu gameMenu = new Menu("Juego");
        MenuItem newGame = new MenuItem("Nuevo Juego");
        MenuItem hint = new MenuItem("Ayuda");
        MenuItem exit = new MenuItem("Salir");
        
        newGame.setOnAction(e -> startNewGame());
        hint.setOnAction(e -> showHelp());
        exit.setOnAction(e -> System.exit(0));
        
        gameMenu.getItems().addAll(newGame, hint, new SeparatorMenuItem(), exit);
        
        Menu actionsMenu = new Menu("Acciones");
        MenuItem drawCards = new MenuItem("Sacar Cartas (B)");
        MenuItem reloadDraw = new MenuItem("Recargar Mazo (C)");
        MenuItem autoFoundation = new MenuItem("Auto a Fundación (A)");
        MenuItem undo = new MenuItem("Deshacer (Ctrl+Z)"); // Nuevo
        
        drawCards.setOnAction(e -> drawCards());
        reloadDraw.setOnAction(e -> reloadDrawPile());
        autoFoundation.setOnAction(e -> moveWasteToFoundation());
        undo.setOnAction(e -> deshacerMovimiento()); // Nuevo
        
        actionsMenu.getItems().addAll(drawCards, reloadDraw, autoFoundation, 
                                    new SeparatorMenuItem(), undo); // Modificado
        
        menuBar.getMenus().addAll(gameMenu, actionsMenu);
        root.setTop(menuBar);
    }
    
    private void setupUI() {
        setupTopArea();
        setupFoundationArea();
        setupTableauArea();
        setupStatusArea();
    }
    
    private void setupTopArea() {
        topArea = new HBox(20);
        topArea.setAlignment(Pos.CENTER);
        
        VBox drawSection = new VBox(5);
        drawSection.setAlignment(Pos.CENTER);
        Label drawLabel = new Label("Mazo");
        drawLabel.setTextFill(Color.WHITE);
        drawLabel.setStyle("-fx-font-weight: bold;");
        
        drawPileSlot = createDrawPileSlot();
        drawSection.getChildren().addAll(drawLabel, drawPileSlot);
        
        VBox wasteSection = new VBox(5);
        wasteSection.setAlignment(Pos.CENTER);
        Label wasteLabel = new Label("Descarte");
        wasteLabel.setTextFill(Color.WHITE);
        wasteLabel.setStyle("-fx-font-weight: bold;");
        
        wastePileSlot = createWastePileSlot();
        wasteSection.getChildren().addAll(wasteLabel, wastePileSlot);
        
        topArea.getChildren().addAll(drawSection, wasteSection);
    }
    
    private void setupFoundationArea() {
        foundationArea = new HBox(10);
        foundationArea.setAlignment(Pos.CENTER);
        foundationSlots = new ArrayList<>();
        
        Label foundationLabel = new Label("Fundaciones (As → Rey):");
        foundationLabel.setTextFill(Color.WHITE);
        foundationLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        
        VBox foundationSection = new VBox(10);
        foundationSection.setAlignment(Pos.CENTER);
        
        HBox foundationCards = new HBox(10);
        foundationCards.setAlignment(Pos.CENTER);
        
        String[] suits = {"♣", "♦", "♥", "♠"};
        for (int i = 0; i < 4; i++) {
            StackPane slot = createFoundationSlot(suits[i]);
            setupFoundationClickHandler(slot, i);
            foundationSlots.add(slot);
            foundationCards.getChildren().add(slot);
        }
        
        foundationSection.getChildren().addAll(foundationLabel, foundationCards);
        foundationArea.getChildren().add(foundationSection);
    }
    
    private void setupTableauArea() {
        tableauArea = new HBox(12);
        tableauArea.setAlignment(Pos.TOP_CENTER);
        tableauArea.setPadding(new Insets(15, 0, 0, 0));
        tableauColumns = new ArrayList<>();
        
        for (int i = 0; i < 7; i++) {
            Pane column = new Pane();
            column.setMinWidth(CARD_WIDTH + 15);
            column.setMinHeight(500);
            column.setStyle("-fx-border-color: rgba(255,255,255,0.3); -fx-border-width: 1; -fx-border-radius: 5;");

            Label columnLabel = new Label(String.valueOf(i + 1));
            columnLabel.setTextFill(Color.LIGHTGRAY);
            columnLabel.setStyle("-fx-font-size: 12;");
            columnLabel.setLayoutX(8);
            columnLabel.setLayoutY(8);
            column.getChildren().add(columnLabel);

            setupTableauClickHandler(column, i);
            tableauColumns.add(column);
            tableauArea.getChildren().add(column);
        }
    }

    private void setupStatusArea() {
        statusLabel = new Label("¡Listo para jugar!");
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        
        gameInfoLabel = new Label("Klondike Solitaire - Haz click en las cartas para moverlas");
        gameInfoLabel.setTextFill(Color.LIGHTGRAY);
        gameInfoLabel.setStyle("-fx-font-size: 11;");
        
        undoButton = new Button("⟲ Deshacer");
        undoButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                           "-fx-font-weight: bold; -fx-border-radius: 5;");
        undoButton.setOnAction(e -> deshacerMovimiento());
        undoButton.setDisable(true); 
        
    }
    
    private StackPane createWastePileSlot() {
        StackPane slot = new StackPane();
        slot.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        
        Rectangle rect = new Rectangle(CARD_WIDTH, CARD_HEIGHT);
        rect.setFill(Color.TRANSPARENT);
        rect.setStroke(Color.WHITE);
        rect.setStrokeWidth(3);
        rect.getStrokeDashArray().addAll(7.0, 7.0);
        rect.setArcWidth(12);
        rect.setArcHeight(12);
        
        slot.getChildren().add(rect);
        return slot;
    }
    
    private StackPane createDrawPileSlot() {
        StackPane slot = new StackPane();
        slot.setPrefSize(CARD_WIDTH, CARD_HEIGHT);

        Rectangle rect = new Rectangle(CARD_WIDTH, CARD_HEIGHT);
        rect.setFill(Color.rgb(0, 0, 0, 0.3));
        rect.setStroke(Color.WHITE);
        rect.setStrokeWidth(3);
        rect.setArcWidth(12);
        rect.setArcHeight(12);

        try {
            String imagePath = "C:\\Users\\Deniz\\Documents\\Algoritmos\\SolitarioGUI\\src\\solitariogui\\Cartas\\Cartas\\Volteada.png";
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                Image image = new Image(imageFile.toURI().toString());
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(90);
                imageView.setFitHeight(130);
                imageView.setPreserveRatio(true);
                slot.getChildren().addAll(rect, imageView);
            } else {
                Label label = new Label("🂠");
                label.setStyle("-fx-font-size: 30; -fx-text-fill: white;");
                slot.getChildren().addAll(rect, label);
            }
        } catch (Exception e) {
            Label label = new Label("🂠");
            label.setStyle("-fx-font-size: 30; -fx-text-fill: white;");
            slot.getChildren().addAll(rect, label);
        }

        slot.setOnMouseClicked(e -> {
            DrawPile drawPile = solitaireGame.getDrawPile();
            if (drawPile != null && !drawPile.hayCartas()) {
                reloadDrawPile();
            } else {
                drawCards();
            }
        });

        return slot;
    }
    
    private StackPane createFoundationSlot(String suit) {
        StackPane slot = new StackPane();
        slot.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        
        Rectangle rect = new Rectangle(CARD_WIDTH, CARD_HEIGHT);
        rect.setFill(Color.rgb(255, 215, 0, 0.1));
        rect.setStroke(Color.GOLD);
        rect.setStrokeWidth(3);
        rect.setArcWidth(12);
        rect.setArcHeight(12);
        
        Label suitLabel = new Label(suit);
        suitLabel.setStyle("-fx-font-size: 24; -fx-text-fill: gold; -fx-font-weight: bold;");
        
        slot.getChildren().addAll(rect, suitLabel);
        return slot;
    }
    
    private CardView createCardView(CartaInglesa carta) {
        if (carta == null) return null;
        
        String suit = getSuitSymbol(carta.getPalo());
        String rank = getRankSymbol(carta.getValor());
        boolean faceUp = carta.isFaceup();
        
        CardView cardView = new CardView(suit, rank, faceUp, carta);
        
        cardView.setOnMouseClicked(event -> {
            if (selectedCard == null && faceUp) {
                selectCard(cardView);
            } else if (selectedCard == cardView) {
                deselectCard();
            }
            event.consume();
        });
        
        return cardView;
    }
    
    private void setupTableauClickHandler(Pane column, int columnIndex) {
        column.setOnMouseClicked(event -> {
            if (selectedCard != null) {
                if (sourceLocation.equals("waste")) {
                    WastePile wastePile = solitaireGame.getWastePile();
                    CartaInglesa carta = wastePile.verCarta();

                    TableauDeck tableau = solitaireGame.getTableau().get(columnIndex);
                    boolean tableauVacioAntes = tableau.isEmpty();

                    if (solitaireGame.moveWasteToTableau(columnIndex + 1)) {
                        Movimiento movimiento = new Movimiento(Movimiento.TipoMovimiento.WASTE_TO_TABLEAU, 
                                                             -1, columnIndex, carta);
                        pilaMovimientos.push(movimiento);

                        updateStatus("Carta movida del descarte al tableau " + (columnIndex + 1));
                        deselectCard();
                        refreshDisplay();
                        actualizarBotonDeshacer();
                    } else {
                        updateStatus("Movimiento no válido");
                        animateInvalidMove(column);
                    }
                } else if (sourceLocation.equals("tableau")) {
                    if (sourceTableauIndex != columnIndex) {
                        TableauDeck origenTableau = solitaireGame.getTableau().get(sourceTableauIndex);
                        CartaInglesa cartaSeleccionada = selectedCard.getCarta();

                        int cantidadAMover = contarCartasAMover(origenTableau, cartaSeleccionada);

                        boolean seVolteraUnaCarta = habriaCartaParaVoltear(origenTableau, cantidadAMover);

                        if (solitaireGame.moveTableauToTableau(sourceTableauIndex + 1, columnIndex + 1)) {
                            Movimiento movimiento = new Movimiento(Movimiento.TipoMovimiento.TABLEAU_TO_TABLEAU, 
                                                                 sourceTableauIndex, columnIndex, cartaSeleccionada, cantidadAMover);
                            movimiento.setCartaVolteada(seVolteraUnaCarta);
                            pilaMovimientos.push(movimiento);

                            updateStatus("Cartas movidas del tableau " + (sourceTableauIndex + 1) + 
                                       " al tableau " + (columnIndex + 1));
                            deselectCard();
                            refreshDisplay();
                            actualizarBotonDeshacer();
                        } else {
                            updateStatus("Movimiento no válido");
                            animateInvalidMove(column);
                        }
                    }
                }
            }
            event.consume();
        });
    }
    
    private void setupFoundationClickHandler(StackPane slot, int foundationIndex) {
        slot.setOnMouseClicked(event -> {
            if (selectedCard != null) {
                boolean moved = false;
                CartaInglesa carta = null;
                Movimiento.TipoMovimiento tipoMovimiento = null;
                int origenIndex = -1;
                boolean seVolteraUnaCarta = false;

                if (sourceLocation.equals("waste")) {
                    WastePile wastePile = solitaireGame.getWastePile();
                    carta = wastePile.verCarta();
                    tipoMovimiento = Movimiento.TipoMovimiento.WASTE_TO_FOUNDATION;
                    moved = solitaireGame.moveWasteToFoundation();
                    if (moved) {
                        updateStatus("Carta movida del descarte a la fundación");
                    }
                } else if (sourceLocation.equals("tableau")) {
                    TableauDeck tableau = solitaireGame.getTableau().get(sourceTableauIndex);
                    carta = tableau.getUltimaCarta();
                    tipoMovimiento = Movimiento.TipoMovimiento.TABLEAU_TO_FOUNDATION;
                    origenIndex = sourceTableauIndex;

                    seVolteraUnaCarta = habriaCartaParaVoltear(tableau, 1);

                    moved = solitaireGame.moveTableauToFoundation(sourceTableauIndex + 1);
                    if (moved) {
                        updateStatus("Carta movida del tableau " + (sourceTableauIndex + 1) + " a la fundación");
                    }
                }

                if (moved && carta != null) {
                    Movimiento movimiento = new Movimiento(tipoMovimiento, origenIndex, foundationIndex, carta);
                    movimiento.setCartaVolteada(seVolteraUnaCarta);
                    pilaMovimientos.push(movimiento);

                    deselectCard();
                    refreshDisplay();
                    actualizarBotonDeshacer();

                    if (solitaireGame.isGameOver()) {
                        showVictoryDialog();
                    }
                } else {
                    updateStatus("Movimiento no válido a la fundación");
                    animateInvalidMove(slot);
                }
            }
            event.consume();
        });
    }
    
    private void selectCard(CardView card) {
        selectedCard = card;

        if (wastePileSlot.getChildren().contains(card)) {
            sourceLocation = "waste";
        } else {
            for (int i = 0; i < tableauColumns.size(); i++) {
                Pane column = (Pane) tableauColumns.get(i);
                if (column.getChildren().contains(card)) {
                    sourceLocation = "tableau";
                    sourceTableauIndex = i;
                    break;
                }
            }
        }

        card.setStyle("-fx-effect: dropshadow(gaussian, yellow, 10, 0.7, 0, 0);");
        card.setScaleX(1.1);
        card.setScaleY(1.1);

        updateStatus("Carta seleccionada - Haz click en el destino");
    }
    
    private void deselectCard() {
        if (selectedCard != null) {
            selectedCard.setStyle("");
            selectedCard.setScaleX(1.0);
            selectedCard.setScaleY(1.0);
            selectedCard = null;
            sourceLocation = null;
            sourceTableauIndex = -1;
            updateStatus("Selección cancelada");
        }
    }
    
    private void deshacerMovimiento() {
        if (pilaMovimientos.isEmpty()) {
            updateStatus("No hay movimientos que deshacer");
            return;
        }

        Movimiento ultimoMovimiento = pilaMovimientos.pop();

        switch (ultimoMovimiento.getTipo()) {
            case WASTE_TO_TABLEAU:
                deshacerWasteToTableau(ultimoMovimiento);
                break;
            case WASTE_TO_FOUNDATION:
                deshacerWasteToFoundation(ultimoMovimiento);
                break;
            case TABLEAU_TO_TABLEAU:
                deshacerTableauToTableau(ultimoMovimiento);
                break;
            case TABLEAU_TO_FOUNDATION:
                deshacerTableauToFoundation(ultimoMovimiento);
                break;
            case DRAW_CARDS:
                deshacerDrawCards(ultimoMovimiento);
                break;
            case RELOAD_DRAW_PILE:
                deshacerReloadDrawPile(ultimoMovimiento);
                break;
        }

        refreshDisplay();
        actualizarBotonDeshacer();
        updateStatus("Movimiento deshecho");
    }
    
    private void deshacerWasteToTableau(Movimiento movimiento) {
        TableauDeck tableau = solitaireGame.getTableau().get(movimiento.getDestino());
        WastePile wastePile = solitaireGame.getWastePile();

        CartaInglesa carta = tableau.removerUltimaCarta();
        if (carta != null) {
            ArrayList<CartaInglesa> cartasParaWaste = new ArrayList<>();
            cartasParaWaste.add(carta);
            wastePile.addCartas(cartasParaWaste);
        }
    }
    
    private void deshacerWasteToFoundation(Movimiento movimiento) {
        FoundationDeck foundation = solitaireGame.foundation.get(movimiento.getDestino());
        WastePile wastePile = solitaireGame.getWastePile();

        CartaInglesa carta = foundation.removerUltimaCarta();
        if (carta != null) {
            ArrayList<CartaInglesa> cartasParaWaste = new ArrayList<>();
            cartasParaWaste.add(carta);
            wastePile.addCartas(cartasParaWaste);
        }
    }
    
    private void deshacerTableauToTableau(Movimiento movimiento) {
        TableauDeck origen = solitaireGame.getTableau().get(movimiento.getOrigen());
        TableauDeck destino = solitaireGame.getTableau().get(movimiento.getDestino());

        ArrayList<CartaInglesa> cartasADevolver = new ArrayList<>();
        for (int i = 0; i < movimiento.getCantidadCartasMovidas(); i++) {
            CartaInglesa carta = destino.removerUltimaCarta();
            if (carta != null) {
                cartasADevolver.add(0, carta); 
            }
        }

        if (movimiento.isCartaVolteada() && !origen.isEmpty()) {
            CartaInglesa cartaAVoltear = origen.getUltimaCarta();
            cartaAVoltear.makeFaceDown();
        }

        for (CartaInglesa carta : cartasADevolver) {
            origen.getCards().add(carta);
        }
    }
    
    private void deshacerTableauToFoundation(Movimiento movimiento) {
        TableauDeck tableau = solitaireGame.getTableau().get(movimiento.getOrigen());
        FoundationDeck foundation = solitaireGame.foundation.get(movimiento.getDestino());

        CartaInglesa carta = foundation.removerUltimaCarta();

        if (carta != null) {
            if (movimiento.isCartaVolteada() && !tableau.isEmpty()) {
                CartaInglesa cartaAVoltear = tableau.getUltimaCarta();
                cartaAVoltear.makeFaceDown();
            }

            tableau.getCards().add(carta);
            carta.makeFaceUp();
        }
    }
    
    private void deshacerDrawCards(Movimiento movimiento) {
        WastePile wastePile = solitaireGame.getWastePile();
        DrawPile drawPile = solitaireGame.getDrawPile();

        ArrayList<CartaInglesa> cartasAMoverADraw = new ArrayList<>();

        int maxCartas = drawPile.getCuantasCartasSeEntregan();
        for (int i = 0; i < maxCartas && wastePile.hayCartas(); i++) {
            CartaInglesa carta = wastePile.getCarta();
            if (carta != null) {
                carta.makeFaceDown(); 
                cartasAMoverADraw.add(0, carta); 
            }
        }

        if (!cartasAMoverADraw.isEmpty()) {
            ArrayList<CartaInglesa> cartasActualesDraw = new ArrayList<>();
            while (drawPile.hayCartas()) {
                ArrayList<CartaInglesa> temp = drawPile.retirarCartas();
                for (CartaInglesa c : temp) {
                    c.makeFaceDown();
                }
                cartasActualesDraw.addAll(0, temp);
            }

            cartasAMoverADraw.addAll(cartasActualesDraw);
            drawPile.recargar(cartasAMoverADraw);
        }

        if (!movimiento.isWasteVacioAntes() && movimiento.getCartaWasteAntes() != null) {
            ArrayList<CartaInglesa> cartasParaWaste = new ArrayList<>();
            cartasParaWaste.add(movimiento.getCartaWasteAntes());
            wastePile.addCartas(cartasParaWaste);
        }
    }
    
    private void deshacerReloadDrawPile(Movimiento movimiento) {
        WastePile wastePile = solitaireGame.getWastePile();
        DrawPile drawPile = solitaireGame.getDrawPile();

        ArrayList<CartaInglesa> todasLasCartas = new ArrayList<>();
        while (drawPile.hayCartas()) {
            ArrayList<CartaInglesa> cartas = drawPile.retirarCartas();
            todasLasCartas.addAll(cartas);
        }

        wastePile.emptyPile();

        if (!movimiento.isWasteVacioAntes() && movimiento.getCartaWasteAntes() != null) {
            ArrayList<CartaInglesa> cartaAnterior = new ArrayList<>();
            cartaAnterior.add(movimiento.getCartaWasteAntes());
            wastePile.addCartas(cartaAnterior);
        }

        if (!todasLasCartas.isEmpty()) {
            wastePile.addCartas(todasLasCartas);
        }
    }
    
    private void actualizarBotonDeshacer() {
        if (undoButton != null) {
            undoButton.setDisable(pilaMovimientos.isEmpty());
        }
    }
    
    private int contarCartasAMover(TableauDeck tableau, CartaInglesa cartaSeleccionada) {
        ArrayList<CartaInglesa> cartas = tableau.getCards();
        int contador = 0;
        boolean encontrada = false;

        for (int i = cartas.size() - 1; i >= 0; i--) {
            CartaInglesa carta = cartas.get(i);
            if (carta.isFaceup()) {
                contador++;
                if (carta == cartaSeleccionada) {
                    encontrada = true;
                    break;
                }
            }
        }

        return encontrada ? contador : 0;
    }
    
    private boolean habriaCartaParaVoltear(TableauDeck tableau, int cartasARemover) {
        ArrayList<CartaInglesa> cartas = tableau.getCards();
        int cartasVisibles = 0;

        for (CartaInglesa carta : cartas) {
            if (carta.isFaceup()) {
                cartasVisibles++;
            }
        }

        return cartasVisibles == cartasARemover && cartas.size() > cartasVisibles;
    }
    
    private void drawCards() {
        WastePile wastePile = solitaireGame.getWastePile();
        DrawPile drawPile = solitaireGame.getDrawPile();

        boolean wasteVacioAntes = !wastePile.hayCartas();
        CartaInglesa cartaWasteAntes = wastePile.verCarta();
        boolean drawVacioAntes = !drawPile.hayCartas();

        solitaireGame.drawCards();

        Movimiento movimiento = new Movimiento(Movimiento.TipoMovimiento.DRAW_CARDS, 
                                             wasteVacioAntes, cartaWasteAntes, drawVacioAntes);
        pilaMovimientos.push(movimiento);

        refreshDisplay();
        updateStatus("Cartas sacadas del mazo");
        actualizarBotonDeshacer();
    }
    
    private void reloadDrawPile() {
        WastePile wastePile = solitaireGame.getWastePile();
        DrawPile drawPile = solitaireGame.getDrawPile();

        boolean wasteVacioAntes = !wastePile.hayCartas();
        CartaInglesa cartaWasteAntes = wastePile.verCarta();
        boolean drawVacioAntes = !drawPile.hayCartas();

        solitaireGame.reloadDrawPile();

        Movimiento movimiento = new Movimiento(Movimiento.TipoMovimiento.RELOAD_DRAW_PILE, 
                                             wasteVacioAntes, cartaWasteAntes, drawVacioAntes);
        pilaMovimientos.push(movimiento);

        refreshDisplay();
        updateStatus("Mazo recargado");
        actualizarBotonDeshacer();
    }
    
    private void moveWasteToFoundation() {
        if (solitaireGame.moveWasteToFoundation()) {
            refreshDisplay();
            updateStatus("Carta movida automáticamente a la fundación");
            
            if (solitaireGame.isGameOver()) {
                showVictoryDialog();
            }
        } else {
            updateStatus("No se puede mover la carta del descarte a ninguna fundación");
        }
    }
    
    private void refreshDisplay() {
        clearAllCards();

        WastePile wastePile = solitaireGame.getWastePile();
        if (wastePile != null && wastePile.hayCartas()) {
            CartaInglesa topCard = wastePile.verCarta();
            if (topCard != null) {
                CardView cardView = createCardView(topCard);
                if (cardView != null) {
                    wastePileSlot.getChildren().add(cardView);
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            FoundationDeck foundation = solitaireGame.foundation.get(i);
            if (!foundation.estaVacio()) {
                CartaInglesa topCard = foundation.getUltimaCarta();
                CardView cardView = createCardView(topCard);
                if (cardView != null) {
                    foundationSlots.get(i).getChildren().add(cardView);
                }
            }
        }

        for (int i = 0; i < 7; i++) {
            TableauDeck tableau = solitaireGame.getTableau().get(i);
            Pane column = (Pane) tableauColumns.get(i);

            if (!tableau.isEmpty()) {
                ArrayList<CartaInglesa> cards = tableau.getCards();

                for (int j = 0; j < cards.size(); j++) {
                    CartaInglesa carta = cards.get(j);
                    CardView cardView = createCardView(carta);

                    if (cardView != null) {
                        cardView.setLayoutX(5);

                        double baseY = 25;
                        double offset = carta.isFaceup() ? 30.0 : 20.0;
                        cardView.setLayoutY(baseY + (j * offset));

                        column.getChildren().add(cardView);
                    }
                }
            }
        }

        updateDrawPileDisplay();
    }
    
    private void clearAllCards() {
        wastePileSlot.getChildren().removeIf(node -> node instanceof CardView);

        foundationSlots.forEach(slot -> 
            slot.getChildren().removeIf(node -> node instanceof CardView));

        tableauColumns.forEach(column -> {
            Pane pane = (Pane) column;
            pane.getChildren().removeIf(node -> node instanceof CardView);
        });
    }
    
    private void updateDrawPileDisplay() {
        Rectangle rect = (Rectangle) drawPileSlot.getChildren().get(0);
        
        DrawPile drawPile = solitaireGame.getDrawPile();
        if (drawPile != null && !drawPile.hayCartas()) {
            rect.setFill(Color.rgb(255, 0, 0, 0.2));
            
            if (drawPileSlot.getChildren().size() > 1) {
                drawPileSlot.getChildren().remove(1);
            }
            
            Label label = new Label("♻");
            label.setStyle("-fx-font-size: 20; -fx-text-fill: orange;");
            drawPileSlot.getChildren().add(label);
        } else {
            rect.setFill(Color.rgb(0, 0, 0, 0.3));
            
            if (drawPileSlot.getChildren().size() > 1) {
                drawPileSlot.getChildren().remove(1);
            }
            
            try {
                String imagePath = "C:\\Users\\Deniz\\Documents\\Algoritmos\\SolitarioGUI\\src\\solitariogui\\Cartas\\Cartas\\Volteada.png";
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString());
                    ImageView imageView = new ImageView(image);
                    imageView.setFitWidth(90);
                    imageView.setFitHeight(130);
                    imageView.setPreserveRatio(true);
                    drawPileSlot.getChildren().add(imageView);
                } else {
                    Label label = new Label("🂠");
                    label.setStyle("-fx-font-size: 30; -fx-text-fill: white;");
                    drawPileSlot.getChildren().add(label);
                }
            } catch (Exception e) {
                Label label = new Label("🂠");
                label.setStyle("-fx-font-size: 30; -fx-text-fill: white;");
                drawPileSlot.getChildren().add(label);
            }
        }
    }
    
    private void startNewGame() {
        solitaireGame = new SolitaireGame();
        pilaMovimientos = new Pila<>(100); // Nueva pila vacía
        deselectCard();
        refreshDisplay();
        actualizarBotonDeshacer();
        updateStatus("¡Nuevo juego iniciado!");
    }
    
    private void showHelp() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ayuda - Klondike Solitaire");
        alert.setHeaderText("Cómo jugar:");
        alert.setContentText(
            "• Click en el mazo para sacar cartas\n" +
            "• Click en una carta para seleccionarla\n" +
            "• Click en el destino para moverla\n" +
            "• Tableau: secuencia descendente, colores alternados\n" +
            "• Fundaciones: As → Rey, mismo palo\n" +
            "• Usa el menú 'Acciones' para movimientos rápidos"
        );
        alert.showAndWait();
    }
    
    private void showVictoryDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("¡Felicitaciones!");
        alert.setHeaderText("¡Has ganado!");
        alert.setContentText("¡Completaste el Solitario Klondike!");
        
        ButtonType newGame = new ButtonType("Nuevo Juego");
        ButtonType exit = new ButtonType("Salir");
        alert.getButtonTypes().setAll(newGame, exit);
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == newGame) {
            startNewGame();
        } else {
            System.exit(0);
        }
    }
    
    private void updateStatus(String message) {
        statusLabel.setText(message);
    }
    
    private void animateInvalidMove(Region target) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(100), target);
        shake.setFromX(0);
        shake.setToX(5);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }
    
    private String getSuitSymbol(Palo palo) {
        switch (palo) {
            case PICA: return "♠";
            case CORAZON: return "♥";
            case DIAMANTE: return "♦";
            case TREBOL: return "♣";
            default: return "♠";
        }
    }
    
    private String getRankSymbol(int valor) {
        switch (valor) {
            case 14: return "A";
            case 11: return "J";
            case 12: return "Q"; 
            case 13: return "K";
            default: return String.valueOf(valor);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

}
