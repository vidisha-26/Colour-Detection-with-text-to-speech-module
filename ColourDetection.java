import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.Color;
import java.awt.Graphics;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.awt.event.*;
import javax.sound.sampled.*;
import marytts.LocalMaryInterface;
import marytts.MaryInterface;
import java.awt.BorderLayout;


class colourEntry {
    String colour;
    int r, g, b;

    public colourEntry(String colour, int r, int g, int b) {
        this.colour = colour;
        this.r = r;
        this.g = g;
        this.b = b;
    }
}

public class ColourDetection {

    public static List<colourEntry> dataset = new ArrayList<>();
    static MaryInterface marytts;

    public static void main(String[] args) {

        String maryBase = new File("marytts").getAbsolutePath();
        System.setProperty("mary.base", maryBase);
        System.setProperty("mary.downloadDir", maryBase + File.separator + "download");

        try {
            marytts = new LocalMaryInterface();
            marytts.setVoice("cmu-slt-hsmm");
        } catch (Exception e) {
            e.printStackTrace();
        }

        String colourFile = "color_names.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(colourFile))) {

            br.readLine(); 
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    try {
                        String colour = parts[0].trim();
                        int r = Integer.parseInt(parts[2].trim());
                        int g = Integer.parseInt(parts[3].trim());
                        int b = Integer.parseInt(parts[4].trim());
                        dataset.add(new colourEntry(colour, r, g, b));
                    } catch (Exception ex) {
                        System.err.println("Skipping invalid line: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading CSV: " + e.getMessage());
        }

        try {
            BufferedImage bi = ImageIO.read(new File("pic2.png"));
            new showImage(bi);
        } catch (IOException e) {
            System.err.println("Error loading image: " + e.getMessage());
        }
    }

    public static String colourDetect(int r, int g, int b, List<colourEntry> dataset) {
        double distance = Double.MAX_VALUE;
        String col = "";
        for (colourEntry entry : dataset) {
            double dist = Math.sqrt(
                    Math.pow(r - entry.r, 2) +
                    Math.pow(g - entry.g, 2) +
                    Math.pow(b - entry.b, 2));
            if (dist < distance) {
                distance = dist;
                col = entry.colour;
            }}return col;}

    public static void speak(String text) {
        if (marytts == null) {
            System.err.println("MaryTTS is NOT initialized");
            return; }
        new Thread(() -> {
            try {
                AudioInputStream audio = marytts.generateAudio(text);
                Clip clip = AudioSystem.getClip();
                clip.open(audio);
                clip.start();
            } catch (Exception e) {
                e.printStackTrace();
            }}).start();
    }

    static class showImage {
        private BufferedImage image;

        public showImage(BufferedImage image) {
            this.image = image;

            JFrame frame = new JFrame("Image Viewer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            JPanel panel = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.drawImage(image, 0, 0, this);
                }
            };

            panel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    int x = e.getX();
                    int y = e.getY();

                    if (x < image.getWidth() && y < image.getHeight()) {
                        int pixel = image.getRGB(x, y);
                        Color color = new Color(pixel, true);

                        int r = color.getRed();
                        int g = color.getGreen();
                        int b = color.getBlue();

                        String nearest = ColourDetection.colourDetect(r, g, b, ColourDetection.dataset);

                        JOptionPane.showMessageDialog(frame, "Nearest colour: " + nearest);

                        ColourDetection.speak(nearest);
                    }
                }
            });

            frame.add(new JScrollPane(panel), BorderLayout.CENTER);
            frame.setVisible(true);
        }
    }
}