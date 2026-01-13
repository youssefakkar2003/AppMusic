package musicplatf;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.*;
import java.io.InputStream;
import java.io.BufferedInputStream;

public class MainApp extends JFrame {

    private JPanel contentPanel;
    private JPanel nowPlayingBar;
    private JLabel songTitle, songArtist, albumArt;
    private JProgressBar progressBar;
    private JButton playPauseBtn;
    private Clip clip;
    private Timer timer;
    private boolean playing = false;

public MainApp() {
    // Look & Feel oscuro de Java puro + verde Spotify manual
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception ignored) {}

    UIManager.put("Panel.background", new Color(18,18,18));
    UIManager.put("OptionPane.background", new Color(18,18,18));
    UIManager.put("Button.background", new Color(30,215,96));
    UIManager.put("Button.foreground", Color.BLACK);

    initUI();
    showHome();
}
    private void initUI() {
        setTitle("Music Platform");
        setSize(1280, 760);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(18,18,18));

        // === SIDEBAR ===
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Color.BLACK);
        sidebar.setPreferredSize(new Dimension(260, 760));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  youssef.org");
        logo.setFont(new Font("Segoe UI Black", Font.BOLD, 28));
        logo.setForeground(new Color(30,215,96));
        logo.setBorder(new EmptyBorder(30,25,50,0));
        sidebar.add(logo);

        String[] items = {"Inicio", "Buscar", "Tu biblioteca", "Añadir Musica"};
        for (String s : items) {
            JLabel item = new JLabel("  " + s);
            item.setForeground(s.equals("Inicio") ? new Color(30,215,96) : Color.WHITE);
            item.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 17));
            item.setBorder(new EmptyBorder(12,25,12,0));
            item.setCursor(new Cursor(Cursor.HAND_CURSOR));
            item.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) { showHome(); }
            });
            sidebar.add(item);
        }
        sidebar.add(Box.createVerticalGlue());

        // === CONTENIDO ===
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(18,18,18));
        contentPanel.setBorder(new EmptyBorder(0,20,0,20));

        // === NOW PLAYING BAR ===
        createNowPlayingBar(); 
        createNowPlayingBar();

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        add(nowPlayingBar, BorderLayout.SOUTH);
    }

    private void createNowPlayingBar() {
        nowPlayingBar = new JPanel(new BorderLayout());
        nowPlayingBar.setBackground(new Color(28,28,28));
        nowPlayingBar.setPreferredSize(new Dimension(1280, 90));
        nowPlayingBar.setBorder(new EmptyBorder(10,20,10,20));

        albumArt = new JLabel();
        albumArt.setPreferredSize(new Dimension(64,64));
        //albumArt.setIcon(new ImageIcon(getClass().getResource("/cover.png")));

        JPanel info = new JPanel(new GridLayout(2,1));
        info.setOpaque(false);
        songTitle = new JLabel("Listo para música");
        songArtist = new JLabel("");
        songTitle.setForeground(Color.WHITE);
        songArtist.setForeground(Color.LIGHT_GRAY);
        songTitle.setFont(new Font("Segoe UI Bold", Font.PLAIN, 16));
        info.add(songTitle);
        info.add(songArtist);

        playPauseBtn = new JButton("▶ Play");
        playPauseBtn.setFont(new Font("Segoe UI Black", Font.PLAIN, 36));
        playPauseBtn.setForeground(new Color(30,215,96));
        playPauseBtn.setBackground(null);
        playPauseBtn.setBorder(null);
        playPauseBtn.setFocusPainted(false);
        playPauseBtn.addActionListener(e -> togglePlayPause());

        progressBar = new JProgressBar();
        progressBar.setForeground(new Color(30,215,96));
        progressBar.setBackground(new Color(60,60,60));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.setOpaque(false);
        left.add(albumArt);
        left.add(info);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(playPauseBtn, BorderLayout.CENTER);
        center.add(progressBar, BorderLayout.SOUTH);

        nowPlayingBar.add(left, BorderLayout.WEST);
        nowPlayingBar.add(center, BorderLayout.CENTER);
    }

    // === PANTALLAS ===
    private void showHome() {
        contentPanel.removeAll();
        JLabel header = new JLabel("Buenas noches", SwingConstants.LEFT);
        header.setFont(new Font("Segoe UI Black", Font.BOLD, 40));
        header.setForeground(Color.WHITE);
        header.setBorder(new EmptyBorder(40,0,30,0));
        contentPanel.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2,5,25,25));
        grid.setBorder(new EmptyBorder(20,0,100,0));
        grid.setOpaque(false);

        for (Estilo e : Conexion.getInstance().getEstilos()) {
            grid.add(createGenreCard(e));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(18,18,18));
        contentPanel.add(scroll);
        refresh();
    }

    private JPanel createGenreCard(Estilo e) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(220,270));
        card.setBackground(new Color(40,40,40));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        try {
            BufferedImage img = ImageIO.read(new URL(e.imagenUrl()));
            Image scaled = img.getScaledInstance(220,220, Image.SCALE_SMOOTH);
            JLabel imgLabel = new JLabel(new ImageIcon(scaled));

            JLabel title = new JLabel("  " + e.nombre());
            title.setFont(new Font("Segoe UI Bold", Font.BOLD, 20));
            title.setForeground(Color.WHITE);
            title.setBackground(new Color(30,215,96));
            title.setOpaque(true);

            card.add(imgLabel, BorderLayout.CENTER);
            card.add(title, BorderLayout.SOUTH);

            card.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) { showGenre(e); }
                public void mouseEntered(java.awt.event.MouseEvent evt) { card.setBackground(new Color(70,70,70)); }
                public void mouseExited(java.awt.event.MouseEvent evt) { card.setBackground(new Color(40,40,40)); }
            });
        } catch (Exception ex) {
            card.add(new JLabel(e.nombre(), SwingConstants.CENTER));
        }
        return card;
    }

    private void showGenre(Estilo e) {
        contentPanel.removeAll();
        JLabel title = new JLabel(e.nombre());
        title.setFont(new Font("Segoe UI Black", Font.BOLD, 60));
        title.setForeground(new Color(30,215,96));
        title.setBorder(new EmptyBorder(60,40,40,40));
        contentPanel.add(title, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(new Color(18,18,18));
        list.setBorder(new EmptyBorder(0,40,100,40));

        for (Artista a : Conexion.getInstance().getArtistasPorEstilo(e.id())) {
            JButton btn = new JButton("  " + a.nombre());
            btn.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 22));
            btn.setForeground(Color.WHITE);
            btn.setBackground(new Color(50,50,50));
            btn.setMaximumSize(new Dimension(900,80));
            btn.setAlignmentX(LEFT_ALIGNMENT);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(ev -> showArtist(a));
            list.add(btn);
            list.add(Box.createRigidArea(new Dimension(0,12)));
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        contentPanel.add(scroll);
        refresh();
    }

private void showArtist(Artista a) {
    contentPanel.removeAll();
    JPanel p = new JPanel();
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setBackground(new Color(18,18,18));
    p.setBorder(new EmptyBorder(50,50,100,50));

    // Foto del artista (opcional)
    try {
        BufferedImage img = ImageIO.read(new URL(a.imagenUrl()));
        Image circle = makeCircle(img, 280);
        JLabel cover = new JLabel(new ImageIcon(circle));
        cover.setAlignmentX(CENTER_ALIGNMENT);
        p.add(cover);
        p.add(Box.createRigidArea(new Dimension(0,40)));
    } catch (Exception ignored) {}

    JLabel name = new JLabel(a.nombre());
    name.setFont(new Font("Segoe UI", Font.BOLD, 52));
    name.setForeground(new Color(30,215,96));
    name.setAlignmentX(CENTER_ALIGNMENT);
    p.add(name);
    p.add(Box.createRigidArea(new Dimension(0,60)));

    // === AQUÍ ESTÁ LA MAGIA: FILTRAMOS CANCIONES ROTAS ===
    for (Cancion c : Conexion.getInstance().getCancionesPorArtista(a.id())) {
        // SI EL ID ESTÁ VACÍO O ES NULL → NO CREAMOS EL BOTÓN
        if (c.idDrive() == null || c.idDrive().trim().isEmpty()) {
            JLabel error = new JLabel("Canción sin enlace: " + c.titulo());
            error.setForeground(Color.RED);
            error.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            p.add(error);
            p.add(Box.createRigidArea(new Dimension(0,15)));
            continue; // saltamos esta canción rota
        }

        // Canción válida → creamos botón normal
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(35,35,35));
        row.setMaximumSize(new Dimension(1000,70));
        row.setBorder(new EmptyBorder(12,25,12,25));

        JLabel song = new JLabel(c.titulo());
        song.setForeground(Color.WHITE);
        song.setFont(new Font("Segoe UI", Font.PLAIN, 19));

        JButton play = new JButton("▶ Play");
        play.setBackground(new Color(30,215,96));
        play.setForeground(Color.BLACK);
        play.setFocusPainted(false);
        play.addActionListener(e -> playSong(c));

        row.add(song, BorderLayout.CENTER);
        row.add(play, BorderLayout.EAST);
        p.add(row);
        p.add(Box.createRigidArea(new Dimension(0,8)));
    }

    contentPanel.add(new JScrollPane(p));
    refresh();
}
private void playSong(Cancion c) {
    // Protección contra canción nula o ID inválido
    if (c == null || c.idDrive() == null || c.idDrive().trim().isEmpty()) {
        return;
    }

    if (clip != null) {
        clip.stop();
        clip.close();
    }
    if (timer != null) {
        timer.stop();
    }

    try {
        String urlStr = "https://drive.google.com/uc?export=download&id="+c.idDrive();
        URL url = new URL(urlStr);
        InputStream input = url.openStream();
        BufferedInputStream bufferedIn = new BufferedInputStream(input);

        AudioInputStream audio = AudioSystem.getAudioInputStream(bufferedIn);
        clip = AudioSystem.getClip();
        clip.open(audio);

        songTitle.setText(c.titulo());
        songArtist.setText(c.artistaNombre());
        playPauseBtn.setText("❚❚ Pause");
        playing = true;

        clip.start();

        timer = new Timer(250, e -> {
            if (clip != null && clip.isOpen()) {
                long position = clip.getMicrosecondPosition();
                long length = clip.getMicrosecondLength();
                int progress = (length > 0) ? (int) (position * 100 / length) : 0;
                progressBar.setValue(progress);
            }
        });
        timer.start();

    } catch (Exception ex) {
        String detailedMessage = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        String htmlMessage = "<html><font color='white'>No se pudo reproducir la canción:<br>" +
                             detailedMessage +
                             ex.toString();
          
        JOptionPane.showMessageDialog(this,
            htmlMessage,
            "Error de reproducción",
            JOptionPane.ERROR_MESSAGE);
    }


}
    private void togglePlayPause() {
        if (clip == null) return;
        if (playing) { clip.stop(); playPauseBtn.setText("Play"); }
        else { clip.start(); playPauseBtn.setText("❚❚ Pause"); }
        playing = !playing;
    }

    private Image getCircle(BufferedImage src, int s) {
        BufferedImage c = new BufferedImage(s,s,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = c.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.fillOval(0,0,s,s);
        g.setComposite(AlphaComposite.SrcIn);
        g.drawImage(src.getScaledInstance(s,s,Image.SCALE_SMOOTH),0,0,null);
        g.dispose();
        return c;
    }

    private void refresh() {
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }

    private Image makeCircle(BufferedImage img, int i) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}