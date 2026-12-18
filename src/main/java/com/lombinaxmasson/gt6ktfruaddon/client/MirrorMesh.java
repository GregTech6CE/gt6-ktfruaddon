package com.lombinaxmasson.gt6ktfruaddon.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.joml.Vector2f;
import org.joml.Vector3f;

/** The two upstream Blender exports contain triangulated OBJ objects with global v/vt/vn indices. */
record MirrorMesh(List<Vertex> plate, List<Vertex> bearing) {
    record Vertex(Vector3f position, Vector2f uv, Vector3f normal) {}

    static MirrorMesh read(BufferedReader reader, boolean large) throws IOException {
        var positions = new ArrayList<Vector3f>();
        var uvs = new ArrayList<Vector2f>();
        var normals = new ArrayList<Vector3f>();
        var plate = new ArrayList<Vertex>();
        var bearing = new ArrayList<Vertex>();
        List<Vertex> output = null;
        for (String line; (line = reader.readLine()) != null;) {
            String[] fields = line.strip().split("\\s+");
            switch (fields[0]) {
                case "v" -> positions.add(vector(fields));
                case "vt" -> uvs.add(new Vector2f(number(fields[1]), 1 - number(fields[2])));
                case "vn" -> normals.add(vector(fields));
                case "o", "g" -> {
                    // Both bases and the small mirror's bearing are in the static block models.
                    output = switch (fields[1]) {
                        case "mirror" -> plate;
                        case "rotate" -> large ? bearing : null;
                        default -> null;
                    };
                }
                case "f" -> {
                    if (output == null) continue;
                    if (fields.length != 4) throw new IOException("Expected a triangulated mirror");
                    for (int i = 1; i <= 3; i++) {
                        String[] face = fields[i].split("/");
                        output.add(new Vertex(positions.get(index(face[0])), uvs.get(index(face[1])),
                                normals.get(index(face[2]))));
                    }
                    // entityCutout uses quads. A repeated final corner leaves the OBJ triangle intact.
                    output.add(output.getLast());
                }
            }
        }
        if (plate.isEmpty() || large && bearing.isEmpty()) throw new IOException("Missing animated mirror geometry");
        return new MirrorMesh(List.copyOf(plate), List.copyOf(bearing));
    }

    private static Vector3f vector(String[] fields) throws IOException {
        return new Vector3f(number(fields[1]), number(fields[2]), number(fields[3]));
    }

    private static float number(String value) throws IOException {
        float result = Float.parseFloat(value);
        if (!Float.isFinite(result)) throw new IOException("Non-finite mirror vertex");
        return result;
    }

    private static int index(String value) { return Integer.parseInt(value) - 1; }
}
