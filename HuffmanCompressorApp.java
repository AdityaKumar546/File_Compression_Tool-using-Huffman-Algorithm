import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;

public class HuffmanCompressorApp extends JFrame {
    private JPanel mainPanel;
    private JButton selectFileButton;
    private JButton compressButton;
    private JButton decompressButton;
    private JToggleButton themeToggle;
    private JSlider compressionSlider;
    private JLabel fileLabel;
    private JLabel statusLabel;
    private JLabel estimatedSizeLabel;
    private JProgressBar progressBar;
    private File selectedFile;
    private boolean isDarkTheme = true;
    
    private Color darkBg = new Color(30, 30, 30);
    private Color darkPanel = new Color(45, 45, 45);
    private Color darkText = new Color(220, 220, 220);
    private Color accentColor = new Color(0, 120, 215);
    
    private Color lightBg = new Color(240, 240, 240);
    private Color lightPanel = new Color(255, 255, 255);
    private Color lightText = new Color(30, 30, 30);
    
    public HuffmanCompressorApp() {
        setTitle("Huffman File Compressor");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        applyTheme();
        
        setVisible(true);
    }
    
    private void initComponents() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Huffman File Compressor", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        themeToggle = new JToggleButton("☀ Light");
        themeToggle.setSelected(false);
        themeToggle.setFocusPainted(false);
        themeToggle.addActionListener(e -> toggleTheme());
        
        topPanel.add(titleLabel, BorderLayout.CENTER);
        topPanel.add(themeToggle, BorderLayout.EAST);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        selectFileButton = new JButton("📁 Select File");
        selectFileButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        selectFileButton.setFocusPainted(false);
        selectFileButton.addActionListener(e -> selectFile());
        
        fileLabel = new JLabel("No file selected");
        fileLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        
        filePanel.add(selectFileButton);
        filePanel.add(fileLabel);
        
        JPanel sliderPanel = new JPanel(new BorderLayout(10, 10));
        sliderPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JLabel sliderLabel = new JLabel("Compression Level (Higher = More Compression)", SwingConstants.CENTER);
        sliderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        compressionSlider = new JSlider(JSlider.HORIZONTAL, 1, 10, 8);
        compressionSlider.setMajorTickSpacing(1);
        compressionSlider.setPaintTicks(true);
        compressionSlider.setPaintLabels(true);
        compressionSlider.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        compressionSlider.addChangeListener(e -> updateEstimatedSize());
        
        estimatedSizeLabel = new JLabel("Select a file to see estimated size", SwingConstants.CENTER);
        estimatedSizeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        estimatedSizeLabel.setForeground(accentColor);
        
        sliderPanel.add(sliderLabel, BorderLayout.NORTH);
        sliderPanel.add(compressionSlider, BorderLayout.CENTER);
        sliderPanel.add(estimatedSizeLabel, BorderLayout.SOUTH);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        compressButton = new JButton("⬇ Compress");
        compressButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        compressButton.setPreferredSize(new Dimension(150, 40));
        compressButton.setFocusPainted(false);
        compressButton.addActionListener(e -> compressFile());
        
        decompressButton = new JButton("⬆ Decompress");
        decompressButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        decompressButton.setPreferredSize(new Dimension(150, 40));
        decompressButton.setFocusPainted(false);
        decompressButton.addActionListener(e -> decompressFile());
        
        buttonPanel.add(compressButton);
        buttonPanel.add(decompressButton);
        
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(600, 25));
        
        statusLabel = new JLabel("Ready", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        centerPanel.add(filePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(sliderPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(buttonPanel);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(progressBar, BorderLayout.SOUTH);
        
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private void updateEstimatedSize() {
        if (selectedFile == null) {
            estimatedSizeLabel.setText("Select a file to see estimated size");
            return;
        }
        
        long originalSize = selectedFile.length();
        int level = compressionSlider.getValue();
        double estimatedRatio = estimateCompressionRatio(level);
        long estimatedSize = (long) (originalSize * estimatedRatio);
        double savingsPercent = (1 - estimatedRatio) * 100;
        
        String text = String.format("Estimated: %s → %s (%.1f%% reduction)", 
            formatFileSize(originalSize), 
            formatFileSize(estimatedSize),
            savingsPercent);
        
        estimatedSizeLabel.setText(text);
    }
    
    private double estimateCompressionRatio(int level) {
        switch(level) {
            case 1: return 0.85;
            case 2: return 0.75;
            case 3: return 0.65;
            case 4: return 0.55;
            case 5: return 0.50;
            case 6: return 0.45;
            case 7: return 0.40;
            case 8: return 0.35;
            case 9: return 0.30;
            case 10: return 0.25;
            default: return 0.50;
        }
    }
    
    private void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        themeToggle.setText(isDarkTheme ? "☀ Light" : "🌙 Dark");
        applyTheme();
    }
    
    private void applyTheme() {
        Color bg = isDarkTheme ? darkBg : lightBg;
        Color panel = isDarkTheme ? darkPanel : lightPanel;
        Color text = isDarkTheme ? darkText : lightText;
        
        getContentPane().setBackground(bg);
        mainPanel.setBackground(bg);
        
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof JPanel) {
                applyThemeToPanel((JPanel) comp, panel, text);
            }
        }
        
        fileLabel.setForeground(text);
        statusLabel.setForeground(text);
        estimatedSizeLabel.setForeground(accentColor);
        
        repaint();
    }
    
    private void applyThemeToPanel(JPanel panel, Color bg, Color fg) {
        panel.setBackground(bg);
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JPanel) {
                applyThemeToPanel((JPanel) comp, bg, fg);
            } else if (comp instanceof JLabel) {
                if (comp != estimatedSizeLabel) {
                    comp.setForeground(fg);
                }
            } else if (comp instanceof JSlider) {
                comp.setBackground(bg);
                comp.setForeground(fg);
            }
        }
    }
    
    private void selectFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            fileLabel.setText(selectedFile.getName() + " (" + formatFileSize(selectedFile.length()) + ")");
            statusLabel.setText("File selected: " + selectedFile.getName());
            updateEstimatedSize();
        }
    }
    
    public void updateProgress(int progress) {
        SwingUtilities.invokeLater(() -> progressBar.setValue(progress));
    }
    
    private void compressFile() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Please select a file first!", "No File", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser saveChooser = new JFileChooser();
        saveChooser.setDialogTitle("Save Compressed File");
        saveChooser.setCurrentDirectory(new File(selectedFile.getParent()));
        saveChooser.setSelectedFile(new File(selectedFile.getName() + ".huff"));
        
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Huffman Compressed Files (*.huff)", "huff");
        saveChooser.setFileFilter(filter);
        
        int userSelection = saveChooser.showSaveDialog(this);
        
        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return;
        }
        
        File outputFile = saveChooser.getSelectedFile();
        if (!outputFile.getAbsolutePath().endsWith(".huff")) {
            outputFile = new File(outputFile.getAbsolutePath() + ".huff");
        }
        
        final String outputPath = outputFile.getAbsolutePath();
        
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                HybridHuffmanCompressor compressor = new HybridHuffmanCompressor(HuffmanCompressorApp.this);
                
                publish(10);
                statusLabel.setText("Reading file...");
                Thread.sleep(100);
                
                publish(20);
                statusLabel.setText("Building frequency map...");
                
                long originalSize = selectedFile.length();
                int level = compressionSlider.getValue();
                
                publish(40);
                statusLabel.setText("Compressing...");
                
                compressor.compress(selectedFile.getAbsolutePath(), outputPath, level);
                
                publish(90);
                long compressedSize = new File(outputPath).length();
                
                double ratio = (1 - (double) compressedSize / originalSize) * 100;
                
                publish(100);
                statusLabel.setText(String.format("Compressed: %s → %s (%.2f%% reduction)", 
                    formatFileSize(originalSize), formatFileSize(compressedSize), ratio));
                
                return null;
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                progressBar.setValue(chunks.get(chunks.size() - 1));
            }
            
            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(HuffmanCompressorApp.this, 
                        "File compressed successfully to:\n" + outputPath, 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(HuffmanCompressorApp.this, 
                        "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("Compression failed");
                    ex.printStackTrace();
                }
                progressBar.setValue(0);
            }
        };
        worker.execute();
    }
    
    private void decompressFile() {
        if (selectedFile == null || !selectedFile.getName().endsWith(".huff")) {
            JOptionPane.showMessageDialog(this, "Please select a .huff file!", "Invalid File", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser saveChooser = new JFileChooser();
        saveChooser.setDialogTitle("Save Decompressed File");
        saveChooser.setCurrentDirectory(new File(selectedFile.getParent()));
        
        String defaultName = selectedFile.getName().replace(".huff", "");
        saveChooser.setSelectedFile(new File(defaultName));
        
        int userSelection = saveChooser.showSaveDialog(this);
        
        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return;
        }
        
        final String outputPath = saveChooser.getSelectedFile().getAbsolutePath();
        
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                HybridHuffmanCompressor compressor = new HybridHuffmanCompressor(HuffmanCompressorApp.this);
                
                publish(10);
                statusLabel.setText("Reading compressed file...");
                Thread.sleep(100);
                
                publish(30);
                statusLabel.setText("Rebuilding Huffman tree...");
                Thread.sleep(100);
                
                publish(50);
                statusLabel.setText("Decompressing...");
                
                compressor.decompress(selectedFile.getAbsolutePath(), outputPath);
                
                publish(90);
                statusLabel.setText("Writing output file...");
                Thread.sleep(100);
                
                publish(100);
                statusLabel.setText("Decompressed to: " + new File(outputPath).getName());
                
                return null;
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                progressBar.setValue(chunks.get(chunks.size() - 1));
            }
            
            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(HuffmanCompressorApp.this, 
                        "File decompressed successfully to:\n" + outputPath, 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(HuffmanCompressorApp.this, 
                        "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("Decompression failed");
                    ex.printStackTrace();
                }
                progressBar.setValue(0);
            }
        };
        worker.execute();
    }
    
    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HuffmanCompressorApp());
    }
}
