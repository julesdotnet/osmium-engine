package main;

import java.awt.Dimension;

import javax.swing.JFrame;

import renderer.RenderCanvas;

public class Display extends JFrame{
	private static final long serialVersionUID = 1L;
	public static final Dimension DEFAULT_SIZE = new Dimension(800, 800);
	private RenderCanvas rc = new RenderCanvas();
	
	public Display() {
		setVisible(true);
		setTitle("Osmium Engine | v0.0.1");
		add(rc);
		setPreferredSize(DEFAULT_SIZE);
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		pack();
	}
	
}