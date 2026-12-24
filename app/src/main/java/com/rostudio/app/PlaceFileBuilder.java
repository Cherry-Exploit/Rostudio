package com.rostudio.app;

final class PlaceFileBuilder {
    private PlaceFileBuilder() {}

    static byte[] build(String scriptName, String source) {
        String safeName = escapeXml(scriptName);
        String bootstrap = "-- Rostudio adds a basic floor so the place is playable immediately.\n"
                + "local floor = Instance.new(\"Part\")\n"
                + "floor.Name = \"Baseplate\"\n"
                + "floor.Size = Vector3.new(512, 1, 512)\n"
                + "floor.Position = Vector3.new(0, -0.5, 0)\n"
                + "floor.Anchored = true\n"
                + "floor.Material = Enum.Material.Grass\n"
                + "floor.Color = Color3.fromRGB(77, 148, 92)\n"
                + "floor.Parent = workspace\n\n";
        String escapedSource = (bootstrap + source).replace("]]>", "]]]]><![CDATA[>");
        String xml = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<roblox version=\"4\">\n"
                + "  <External>null</External><External>nil</External>\n"
                + "  <Item class=\"Workspace\" referent=\"RBX0\"><Properties>"
                + "<string name=\"Name\">Workspace</string>"
                + "<bool name=\"FilteringEnabled\">true</bool>"
                + "<bool name=\"StreamingEnabled\">true</bool>"
                + "</Properties></Item>\n"
                + "  <Item class=\"ServerScriptService\" referent=\"RBX1\"><Properties>"
                + "<string name=\"Name\">ServerScriptService</string>"
                + "</Properties><Item class=\"Script\" referent=\"RBX2\"><Properties>"
                + "<string name=\"Name\">" + safeName + "</string>"
                + "<bool name=\"Disabled\">false</bool>"
                + "<ProtectedString name=\"Source\"><![CDATA[" + escapedSource + "]]></ProtectedString>"
                + "</Properties></Item></Item>\n"
                + "</roblox>";
        return xml.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
