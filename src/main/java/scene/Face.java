package scene;

import java.awt.Color;
import renderer.Texture;

public class Face {
	private int v1, v2, v3;
	private float u1, v1_uv, u2, v2_uv, u3, v3_uv;
	private Color faceColor;
	private Texture texture;

	//constructors
	public Face(int v1, int v2, int v3, float u1, float v1_uv, float u2, float v2_uv, float u3, float v3_uv) {
		this.v1 = v1;
		this.v2 = v2;
		this.v3 = v3;
		this.u1 = u1;
		this.v1_uv = v1_uv;
		this.u2 = u2;
		this.v2_uv = v2_uv;
		this.u3 = u3;
		this.v3_uv = v3_uv;
		this.faceColor = Color.WHITE;
		this.texture = null;
	}

	public Face(int v1, int v2, int v3, float u1, float v1_uv, float u2, float v2_uv, float u3, float v3_uv, Texture texture) {
		this(v1, v2, v3, u1, v1_uv, u2, v2_uv, u3, v3_uv);
		this.texture = texture;
	}

	//simply use u/v of vertex and default color
	public Face(int finalVertices, int finalVertices2, int finalVertices3) {
		this.v1 = finalVertices;
		this.v2 = finalVertices2;
		this.v3 = finalVertices3;
		this.faceColor = Color.WHITE;
		this.texture = null;
	}

	public int[] getVertices() {
		return new int[] {v1, v2, v3};
	}

	public float getU1() { return u1; }
	public float getV1() { return v1_uv; }
	public float getU2() { return u2; }
	public float getV2() { return v2_uv; }
	public float getU3() { return u3; }
	public float getV3() { return v3_uv; }

	public boolean hasPerFaceUVs() {
		return u1 != 0 || v1_uv != 0 || u2 != 0 || v2_uv != 0 || u3 != 0 || v3_uv != 0;
	}

	public Color getColor() {
		return faceColor;
	}

	public Texture getTexture() {
		return texture;
	}

	public void setTexture(Texture texture) {
		this.texture = texture;
	}

	public void setColor(Color color) {
		this.faceColor = color;
	}
}