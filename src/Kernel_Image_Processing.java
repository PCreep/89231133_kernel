/*

!!!VSE SLIKE NAJ BODO V FORMATU JPG!!!

Lahko izberete direktori ali sliko.
V PRIMERU DA IZBERETE DIREKTORI, bo vsaka slika v direktoriju predelana.

Par testnih slik je v mapi "images" v "src"

Po koncu operavij bojo obdelane slike v mapi "processed images", ki bo ustvarjena v istem direktoriju kot izbrana slika/mapa


 */



import java.awt.*;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

    public class Kernel_Image_Processing {

        private JFrame frame;
        private JFileChooser fileChooser;
        private JComboBox<String> operationBox;

        public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> new Kernel_Image_Processing().createAndShowGUI());
        }

        //GUI
        public void createAndShowGUI() {
            frame = new JFrame("Image Processing");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(350, 240);

            fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
            JButton selectImageButton = new JButton("Izberi Sliko/Direktorij");
            selectImageButton.addActionListener(e -> selectImage());

            String[] operations = {
                    "Edge Detection", "Sharpen", "Blur",
                    "Mirror Horizontal", "Mirror Vertical"
            };
            operationBox = new JComboBox<>(operations);

            JButton applyButton = new JButton("Procesiraj");
            applyButton.addActionListener(e -> applyConvolution());

            JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
            panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            panel.add(selectImageButton);
            panel.add(operationBox);
            panel.add(applyButton);

            frame.getContentPane().add(panel);
            frame.setVisible(true);
        }


        private File selectedFile;


        //functions
        private void selectImage() {
            int returnValue = fileChooser.showOpenDialog(frame);
            if (returnValue == JFileChooser.APPROVE_OPTION) {
                selectedFile = fileChooser.getSelectedFile();
                JOptionPane.showMessageDialog(frame, "Selected: " + selectedFile.getAbsolutePath());
            }
        }

        private void applyConvolution() {
            if (selectedFile == null) {
                JOptionPane.showMessageDialog(frame, "Please select an image or folder first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                File outputDir = new File(selectedFile.getParentFile(), "processed_images"); //SAVING direktori
                if (!outputDir.exists()) {
                    outputDir.mkdir();
                }

                if (selectedFile.isDirectory()) {
                    File[] files = selectedFile.listFiles((dir, name) -> name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".png"));
                    if (files != null) {
                        for (File file : files) {
                            processImage(file, outputDir);
                        }
                    } else {
                        JOptionPane.showMessageDialog(frame, "No image files found in the folder.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    processImage(selectedFile, outputDir);
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(frame, "An error occurred while processing the images.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }


        //where the magic happens
        private void processImage(File imageFile, File outputDir) {
            try {
                long startTime = System.nanoTime(); //TIMER

                BufferedImage inputImage = ImageIO.read(imageFile);
                if (inputImage == null) {
                    System.out.println("Failed to load image: " + imageFile.getName());
                    return;
                }

                BufferedImage outputImage;
                String operation = (String) operationBox.getSelectedItem();

                switch (operation) { //KERNELS
                    case "Edge Detection":
                        double[][] edgeDetectionKernel = {
                                {-1, -1, -1},
                                {-1, 8, -1},
                                {-1, -1, -1}
                        };
                        outputImage = applyKernel(inputImage, edgeDetectionKernel);
                        break;
                    case "Sharpen":
                        double[][] sharpenKernel = {
                                {0, -1, 0},
                                {-1, 5, -1},
                                {0, -1, 0}
                        };
                        outputImage = applyKernel(inputImage, sharpenKernel);
                        break;
                    case "Blur":
                        double[][] blurKernel = {
                                {1.0 / 9, 1.0 / 9, 1.0 / 9},
                                {1.0 / 9, 1.0 / 9, 1.0 / 9},
                                {1.0 / 9, 1.0 / 9, 1.0 / 9}
                        };
                        outputImage = applyKernel(inputImage, blurKernel);
                        break;
                    case "Mirror Horizontal":
                        outputImage = applyMirrorKernel(inputImage, true);
                        break;
                    case "Mirror Vertical":
                        outputImage = applyMirrorKernel(inputImage, false);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid operation selected.");
                }

                File outputFile = new File(outputDir, "out_" + imageFile.getName());
                ImageIO.write(outputImage, "jpg", outputFile);

                long endTime = System.nanoTime(); //STOP THE TIMER
                long duration = (endTime - startTime) / 1_000_000;
                System.out.println(imageFile.getName() + " -> " + duration + " ms");

            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error processing image: " + imageFile.getName());
            }
        }

        public static BufferedImage applyMirrorKernel(BufferedImage image, boolean horizontal) {
            int width = image.getWidth();
            int height = image.getHeight();
            BufferedImage outputImage = new BufferedImage(width, height, image.getType());

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int mirroredX;
                    int mirroredY;

                    if (horizontal) {
                        mirroredX = width - 1 - x;
                        mirroredY = y;
                    } else {
                        mirroredX = x;
                        mirroredY = height - 1 - y;
                    }

                    int rgb = image.getRGB(mirroredX, mirroredY);
                    outputImage.setRGB(x, y, rgb);
                }
            }

            return outputImage;
        }

        public static BufferedImage applyKernel(BufferedImage image, double[][] kernel) {
            int width = image.getWidth();
            int height = image.getHeight();
            BufferedImage outputImage = new BufferedImage(width, height, image.getType());

            int kernelSize = kernel.length;
            int offset = kernelSize / 2;

            for (int x = offset; x < width - offset; x++) {
                for (int y = offset; y < height - offset; y++) {
                    double redSum = 0, greenSum = 0, blueSum = 0;

                    //RACUNANJE NOVIH PIXLOV
                    //>>RShift
                    //<<LShift
                    for (int i = 0; i < kernelSize; i++) {
                        for (int j = 0; j < kernelSize; j++) {
                            int pixelX = x + i - offset;
                            int pixelY = y + j - offset;

                            int rgb = image.getRGB(pixelX, pixelY);
                            int red = (rgb >> 16) & 0xFF;
                            int green = (rgb >> 8) & 0xFF;
                            int blue = rgb & 0xFF;

                            redSum += red * kernel[i][j];
                            greenSum += green * kernel[i][j];
                            blueSum += blue * kernel[i][j];
                        }
                    }

                    int newRed = Math.min(Math.max((int) redSum, 0), 255);
                    int newGreen = Math.min(Math.max((int) greenSum, 0), 255);
                    int newBlue = Math.min(Math.max((int) blueSum, 0), 255);

                    int newRgb = (newRed << 16) | (newGreen << 8) | newBlue;
                    outputImage.setRGB(x, y, newRgb);
                }
            }
            return outputImage;
        }
    }