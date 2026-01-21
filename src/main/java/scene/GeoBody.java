package scene;

import java.util.ArrayList;

import renderer.Camera;
import renderer.ScreenPoint;
import renderer.Texture;

public class GeoBody {
	private ArrayList<Point> vertexList;
	private ArrayList<ScreenPoint> screenSpaceVertexList = new ArrayList<>();
	private ArrayList<Face> faceList = new ArrayList<>();
	private Point centroid;
	public static Texture defaultTexture = new Texture();

	public GeoBody(ArrayList<Point> vertex) {
		vertexList = vertex;
		setScreenSpacePoints();
		centroid = getCentroid();

		defaultTexture.loadTexture("/textures/stone type shi.jpg");
	}

	public Point getCentroid() {
		float sumX = 0, sumY = 0, sumZ = 0;
		int n = vertexList.size();
		if (n == 0) {
			return new Point(0, 0, 0, 0, 0);
		}

		for (Point p : vertexList) {
			sumX += p.getX();
			sumY += p.getY();
			sumZ += p.getZ();
		}

		return new Point(sumX / n, sumY / n, sumZ / n, 0, 0);
	}
	
	public void setCentroid() {
		centroid = getCentroid();
	}

	public ArrayList<Point> getVertexList() {
		return vertexList;
	}

	public void setScreenSpacePoints() {
		screenSpaceVertexList.clear();
		for (Point p : getVertexList()) {
			addScreenSpaceVertex(Camera.getInstance().projectToScreenSpace(p));
		}
	}
	
	public void transform(float x, float y, float z) {
		for(Point v : vertexList) {
			v.setX(v.getX() + x);
			v.setY(v.getY() + y);
			v.setZ(v.getZ() + z);
		}
		setCentroid();
	}
	
	public void transform(float xAngle, float distance) {
		for(Point v : vertexList) {
			v.setY((float) (v.getY() + distance * Math.cos(xAngle)));
			v.setY((float) (v.getY() + distance * Math.sin(xAngle)));
		}
	}

	public void setFaceList(Face[] faces) {
		for (Face face : faces) {
			faceList.add(face);
		}
	}

	public ArrayList<Face> getFaceList() {
		return faceList;
	}

	public ArrayList<ScreenPoint> getScreenSpaceVertexList() {
		return screenSpaceVertexList;
	}

	public void addScreenSpaceVertex(ScreenPoint s) {
		screenSpaceVertexList.add(s);
	}

	/**
	 * @param angle, in radians
	 */
	public void rotateX(float angle) {
		for (Point p : getVertexList()) {
			float y = (float) (p.getY() - centroid.getY());
			float z = (float) (p.getZ() - centroid.getZ());
			p.setY((float) ((y * Math.cos(angle)) - (z * Math.sin(angle))) + centroid.getY());
			p.setZ((float) ((y * Math.sin(angle)) + (z * Math.cos(angle))) + centroid.getZ());
		}
		setScreenSpacePoints();
	}

	public void rotateY(float angle) {
		for (Point p : getVertexList()) {
			float x = p.getX() - centroid.getX();
			float z = p.getZ() - centroid.getZ();

			p.setX((float) ((x * Math.cos(angle)) - (z * Math.sin(angle))) + centroid.getX());
			p.setZ((float) ((x * Math.sin(angle)) + (z * Math.cos(angle))) + centroid.getZ());
		}
		setScreenSpacePoints();
	}

	public void rotateZ(float angle) {
		for (Point p : getVertexList()) {
			float x = p.getX() - centroid.getX();
			float y = p.getY() - centroid.getY();

			p.setX((float) (x * Math.cos(angle) - y * Math.sin(angle)) + centroid.getX());
			p.setY((float) (x * Math.sin(angle) + y * Math.cos(angle)) + centroid.getY());

		}
		setScreenSpacePoints();
	}
}
