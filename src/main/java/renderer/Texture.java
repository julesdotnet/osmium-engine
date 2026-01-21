package renderer;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Texture {
	
	private BufferedImage texture;

	public BufferedImage getTexture() {
		return texture;
	}
	
	public void loadTexture(String path) {
		try {
			texture = ImageIO.read(getClass().getResourceAsStream(path));
		} catch(IOException e) {
			e.printStackTrace();
		}
	}
}
