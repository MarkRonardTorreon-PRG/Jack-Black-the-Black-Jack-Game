import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;

public class BlackjackGame extends JFrame {
    // Game State Management
    private enum Screen { MENU, SETTINGS, GAME }
    private Screen currentScreen = Screen.MENU;

    // Blackjack Game Logic Variables
    private ArrayList<Integer> deck;
    private ArrayList<Integer> playerHand;
    private ArrayList<Integer> dealerHand;
    private boolean gameOver;

    // Settings Variables
    private boolean isMusicOn = true;
    private boolean isSfxOn = true;
    private int currentFontSize = 16; // Default size

    // UI Elements
    private JPanel mainPanel;
    private CardLayout cardLayout;

    public BlackjackGame() {
        setTitle("Jack Black the Black Jack Game");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add the different screens
        mainPanel.add(createMenuPanel(), Screen.MENU.name());
        mainPanel.add(createSettingsPanel(), Screen.SETTINGS.name());
        mainPanel.add(createGamePanel(), Screen.GAME.name());

        add(mainPanel);
        showScreen(Screen.MENU);
    }

    private void showScreen(Screen screen) {
        currentScreen = screen;
        cardLayout.show(mainPanel, screen.name());
    }

    // ==========================================
    // 1. MAIN MENU SCREEN
    // ==========================================
    private JPanel createMenuPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCasinoBackground(g, getWidth(), getHeight());
            }
        };
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        // Title
        JLabel titleLabel = new JLabel("JACK BLACK THE BLACK JACK GAME");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 32));
        titleLabel.setForeground(new Color(243, 156, 18)); // Gold
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);

        // Disclaimer
        JLabel disclaimerLabel = new JLabel("<html><center>⚠️ <b>DISCLAIMER:</b> Gambling can be addictive and financially devastating.<br>Please play responsibly. This is a simulation—do not do real gambling!</center></html>");
        disclaimerLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        disclaimerLabel.setForeground(new Color(231, 76, 60)); // Crimson Red
        gbc.gridy = 1;
        panel.add(disclaimerLabel, gbc);

        // Play Button
        JButton playButton = createStyledButton("Play Game");
        playButton.addActionListener(e -> {
            initGame();
            showScreen(Screen.GAME);
        });
        gbc.gridy = 2;
        panel.add(playButton, gbc);

        // Settings Button
        JButton settingsButton = createStyledButton("Settings");
        settingsButton.addActionListener(e -> showScreen(Screen.SETTINGS));
        gbc.gridy = 3;
        panel.add(settingsButton, gbc);

        // Quit Button
        JButton quitButton = createStyledButton("Quit");
        quitButton.addActionListener(e -> System.exit(0));
        gbc.gridy = 4;
        panel.add(quitButton, gbc);

        return panel;
    }

    // ==========================================
    // 2. SETTINGS SCREEN
    // ==========================================
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCasinoBackground(g, getWidth(), getHeight());
            }
        };
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;

        JLabel settingsTitle = new JLabel("SETTINGS");
        settingsTitle.setFont(new Font("Arial", Font.BOLD, 28));
        settingsTitle.setForeground(Color.WHITE);
        gbc.gridy = 0;
        panel.add(settingsTitle, gbc);

        // Music Toggle Button
        JButton musicButton = createStyledButton("Music: ON");
        musicButton.addActionListener(e -> {
            isMusicOn = !isMusicOn;
            musicButton.setText("Music: " + (isMusicOn ? "ON" : "OFF"));
        });
        gbc.gridy = 1;
        panel.add(musicButton, gbc);

        // SFX Toggle Button
        JButton sfxButton = createStyledButton("SFX: ON");
        sfxButton.addActionListener(e -> {
            isSfxOn = !isSfxOn;
            sfxButton.setText("SFX: " + (isSfxOn ? "ON" : "OFF"));
        });
        gbc.gridy = 2;
        panel.add(sfxButton, gbc);

        // Text Size Toggle Button
        JButton sizeButton = createStyledButton("Text Size: Medium");
        sizeButton.addActionListener(e -> {
            if (currentFontSize == 12) {
                currentFontSize = 16;
                sizeButton.setText("Text Size: Medium");
            } else if (currentFontSize == 16) {
                currentFontSize = 20;
                sizeButton.setText("Text Size: Large");
            } else {
                currentFontSize = 12;
                sizeButton.setText("Text Size: Small");
            }
            mainPanel.repaint(); // Updates text display scaling dynamically
        });
        gbc.gridy = 3;
        panel.add(sizeButton, gbc);

        // Back Button
        JButton backButton = createStyledButton("Back to Menu");
        backButton.addActionListener(e -> showScreen(Screen.MENU));
        gbc.gridy = 4;
        panel.add(backButton, gbc);

        return panel;
    }

    // ==========================================
    // 3. ACTUAL GAMEPLAY SCREEN
    // ==========================================
    private JLabel statusLabel;
    private JButton hitButton;
    private JButton standButton;

    private JPanel createGamePanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawCasinoBackground(g, getWidth(), getHeight());

                // Font adjustments based on user settings
                g2d.setFont(new Font("Arial", Font.BOLD, currentFontSize));

                // Draw Dealer Hand UI
                g2d.setColor(Color.WHITE);
                g2d.drawString("Dealer Hand: " + (gameOver ? calculateScore(dealerHand) : "?"), 50, 40);
                for (int i = 0; i < dealerHand.size(); i++) {
                    if (i == 1 && !gameOver) {
                        drawCardSprite(g2d, 50 + (i * 75), 55, "??", Color.RED);
                    } else {
                        drawCardSprite(g2d, 50 + (i * 75), 55, getCardName(dealerHand.get(i)), Color.BLACK);
                    }
                }

                // Draw Player Hand UI
                g2d.setColor(Color.WHITE);
                g2d.drawString("Player Hand: " + calculateScore(playerHand), 50, 210);
                for (int i = 0; i < playerHand.size(); i++) {
                    drawCardSprite(g2d, 50 + (i * 75), 225, getCardName(playerHand.get(i)), Color.BLUE);
                }
            }
        };

        panel.setLayout(null);

        statusLabel = new JLabel("Your Turn", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBounds(200, 350, 300, 25);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(statusLabel);

        hitButton = createStyledButton("Hit");
        hitButton.setBounds(230, 390, 110, 35);
        hitButton.addActionListener(e -> {
            if (!gameOver) {
                playerHand.add(drawCard());
                if (calculateScore(playerHand) > 21) {
                    endGame("You Busted! Dealer Wins.");
                }
                panel.repaint();
            }
        });
        panel.add(hitButton);

        standButton = createStyledButton("Stand");
        standButton.setBounds(360, 390, 110, 35);
        standButton.addActionListener(e -> {
            if (!gameOver) {
                while (calculateScore(dealerHand) < 17) {
                    dealerHand.add(drawCard());
                }
                int pScore = calculateScore(playerHand);
                int dScore = calculateScore(dealerHand);

                if (dScore > 21 || pScore > dScore) endGame("You Win!");
                else if (dScore > pScore) endGame("Dealer Wins!");
                else endGame("It's a Tie!");
                panel.repaint();
            }
        });
        panel.add(standButton);

        JButton menuButton = createStyledButton("Menu");
        menuButton.setBounds(20, 410, 90, 30);
        menuButton.setFont(new Font("Arial", Font.BOLD, 12));
        menuButton.addActionListener(e -> showScreen(Screen.MENU));
        panel.add(menuButton);

        return panel;
    }

    // ==========================================
    // UTILITY ENGINE HELPERS
    // ==========================================
    private void initGame() {
        deck = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            for (int value = 2; value <= 14; value++) {
                deck.add(value);
            }
        }
        Collections.shuffle(deck);

        playerHand = new ArrayList<>();
        dealerHand = new ArrayList<>();
        gameOver = false;

        playerHand.add(drawCard());
        playerHand.add(drawCard());
        dealerHand.add(drawCard());
        dealerHand.add(drawCard());

        if (statusLabel != null) {
            statusLabel.setText("Your Turn");
            hitButton.setEnabled(true);
            standButton.setEnabled(true);
        }
    }

    private int drawCard() {
        if (deck.isEmpty()) initGame();
        return deck.remove(0);
    }

    private int calculateScore(ArrayList<Integer> hand) {
        int score = 0;
        int aces = 0;
        for (int card : hand) {
            if (card > 10 && card < 14) score += 10;
            else if (card == 14) { score += 11; aces++; }
            else score += card;
        }
        while (score > 21 && aces > 0) {
            score -= 10;
            aces--;
        }
        return score;
    }

    private String getCardName(int value) {
        if (value <= 10) return String.valueOf(value);
        if (value == 11) return "J";
        if (value == 12) return "Q";
        if (value == 13) return "K";
        return "A";
    }

    private void endGame(String message) {
        gameOver = true;
        statusLabel.setText(message);
        hitButton.setEnabled(false);
        standButton.setEnabled(false);
    }

    private void drawCardSprite(Graphics2D g, int x, int y, String value, Color theme) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, 65, 90, 12, 12);
        g.setColor(theme);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, 65, 90, 12, 12);
        
        g.setFont(new Font("Arial", Font.BOLD, currentFontSize + 2));
        g.drawString(value, x + 18, y + 50);
    }

    private void drawCasinoBackground(Graphics g, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;
        GradientPaint gp = new GradientPaint(0, 0, new Color(11, 71, 30), 0, height, new Color(24, 137, 61));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, width, height);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setPreferredSize(new Dimension(200, 40));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(44, 62, 80));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219), 2));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlackjackGame().setVisible(true));
    }
}