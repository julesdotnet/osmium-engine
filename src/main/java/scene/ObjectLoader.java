package scene;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;


public class ObjectLoader {
	public GeoBody loadObject(String filePath) throws Exception {
		
		if(!filePath.endsWith(".obj")) throw new IllegalArgumentException("Loading " + filePath + " failed! Only .obj files are supported!");

		ArrayList<Point> vertexList = new ArrayList<>();
		ArrayList<Face> faceList = new ArrayList<>();
		ArrayList<float[]> textureCoords = new ArrayList<>();
		
		InputStream source = getClass().getResourceAsStream(filePath);
		BufferedReader objReader = new BufferedReader(new InputStreamReader(source));
		
		try {
			String line;
			while((line = objReader.readLine()) != null) {
				if(lineIsVertex(line)) {
					String clean = line.substring(2);
					String[] vertices = clean.split(" ");
					float[] finalVertices = {Float.parseFloat(vertices[0]), Float.parseFloat(vertices[1]), -Float.parseFloat(vertices[2]) + 10f};
					vertexList.add(new Point(finalVertices[0], finalVertices[1], finalVertices[2], 0f, 0f));
					continue;
				}
				
				if(lineIsUVRatio(line)) {
					String clean = line.substring(3);
					String[] uv = clean.split(" ");
					textureCoords.add(new float[] {Float.parseFloat(uv[0]), Float.parseFloat(uv[1])});
				}
				
				if(lineIsFace(line)) {
				    String clean = line.substring(2);
				    String[] faceData = clean.split(" ");

				    if (faceData.length != 3) continue;

				    int[] vIndices = new int[3];
				    float[] uvs = new float[6];

				    for(int i = 0; i < 3; i++) {
				        String[] vRef = faceData[i].split("/");

				        vIndices[i] = Integer.parseInt(vRef[0]) - 1;

				        if(vRef.length > 1 && !vRef[1].isEmpty()) {
				            int uvIndex = Integer.parseInt(vRef[1]) - 1;
				            float[] uv = textureCoords.get(uvIndex);
				            uvs[i*2] = uv[0];      
				            uvs[i*2 + 1] = uv[1]; 
				        } else {
				            uvs[i*2] = 0f;
				            uvs[i*2 + 1] = 0f;
				        }
				    }

				    faceList.add(new Face(
				        vIndices[0], vIndices[1], vIndices[2],
				        uvs[0], 1f - uvs[1], uvs[2], 1f - uvs[3], uvs[4], 1f - uvs[5],
				        null
				    ));
				}

			}
			System.out.println(line);
		} catch (IOException e) {
			e.printStackTrace();
		}
		GeoBody ret = new GeoBody(vertexList);
		ret.setFaceList(faceList.toArray(new Face[faceList.size()]));
		return ret;
	}
	
	private boolean lineIsVertex(String line) {
		if(!line.isBlank() && line.charAt(0) == 'v' && line.charAt(1) != 't' && line.charAt(1) != 'n') {
			return true;
		}
		return false;
	}
	
	private boolean lineIsFace(String line) {
		if(!line.isBlank() && line.charAt(0) == 'f') {
			return true;
		}
		return false;
	}
	
	private boolean lineIsUVRatio(String line) {
		if(!line.isBlank() && line.charAt(0) == 'v' && line.charAt(1) == 't') {
			return true;
		}
		return false;
	}
}
