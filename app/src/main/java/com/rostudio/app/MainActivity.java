package com.rostudio.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final int REQUEST_SAVE = 21;
    private static final int REQUEST_OPEN = 22;
    private static final String PREFS = "rostudio_draft";
    private static final String DEFAULT_SCRIPT =
            "-- Rostudio mobile draft\n"
                    + "-- Write Luau here, then review it before publishing.\n\n"
                    + "local Players = game:GetService(\"Players\")\n\n"
                    + "Players.PlayerAdded:Connect(function(player)\n"
                    + "\tprint(player.Name .. \" joined the game\")\n"
                    + "end)\n";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService publisherExecutor = Executors.newSingleThreadExecutor();
    private final Runnable autosave = this::saveDraft;
    private EditText projectName;
    private EditText scriptEditor;
    private TextView status;
    private KeyVault keyVault;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(17, 22, 41));
        getWindow().setNavigationBarColor(Color.rgb(17, 22, 41));
        keyVault = new KeyVault(this);
        setContentView(buildUi());
        restoreDraft();
    }

    private View buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.rgb(17, 22, 41));
        page.setPadding(dp(16), dp(12), dp(16), dp(10));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView mark = new TextView(this);
        mark.setText("R");
        mark.setTextColor(Color.WHITE);
        mark.setTextSize(21);
        mark.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        mark.setGravity(Gravity.CENTER);
        GradientDrawable markBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(137, 120, 255), Color.rgb(67, 218, 227)}
        );
        markBg.setCornerRadius(dp(15));
        mark.setBackground(markBg);
        header.addView(mark, new LinearLayout.LayoutParams(dp(46), dp(46)));

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(12), 0, 0, 0);
        TextView title = label("Rostudio", 21, Color.WHITE, true);
        TextView subtitle = label("LUAU MOBILE EDITOR  •  v0.2.0", 10, 0xFF9BA7CC, true);
        brandText.addView(title);
        brandText.addView(subtitle);
        header.addView(brandText, new LinearLayout.LayoutParams(0, -2, 1));

        TextView chip = label("BETA", 10, 0xFF63E0C6, true);
        chip.setPadding(dp(10), dp(7), dp(10), dp(7));
        chip.setBackground(roundRect(0x1E63E0C6, 0x3363E0C6, 20));
        header.addView(chip);
        page.addView(header);

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.VERTICAL);
        nameRow.setPadding(0, dp(18), 0, dp(9));
        nameRow.addView(label("PROJECT NAME", 10, 0xFF8794BA, true));
        projectName = new EditText(this);
        projectName.setSingleLine(true);
        projectName.setTextSize(16);
        projectName.setTextColor(Color.WHITE);
        projectName.setHintTextColor(0xFF6D789A);
        projectName.setHint("My Roblox game");
        projectName.setPadding(dp(12), 0, dp(12), 0);
        projectName.setBackground(roundRect(0xFF202944, 0xFF303A5B, 10));
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, dp(44));
        nameParams.topMargin = dp(7);
        nameRow.addView(projectName, nameParams);
        page.addView(nameRow);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        Button templates = smallButton("Templates");
        templates.setOnClickListener(this::showTemplates);
        toolbar.addView(templates, new LinearLayout.LayoutParams(0, dp(40), 1.1f));

        Button openButton = smallButton("Open");
        openButton.setOnClickListener(view -> openScript());
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(0, dp(40), 0.8f);
        actionParams.leftMargin = dp(7);
        toolbar.addView(openButton, actionParams);

        Button saveButton = smallButton("Save .lua");
        saveButton.setOnClickListener(view -> saveScript());
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(0, dp(40), 1f);
        saveParams.leftMargin = dp(7);
        toolbar.addView(saveButton, saveParams);
        page.addView(toolbar);

        LinearLayout editorHeading = new LinearLayout(this);
        editorHeading.setGravity(Gravity.CENTER_VERTICAL);
        editorHeading.setPadding(0, dp(13), 0, dp(7));
        TextView fileName = label("Main.server.lua", 12, 0xFFE6E9F7, true);
        fileName.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        editorHeading.addView(fileName, new LinearLayout.LayoutParams(0, -2, 1));
        editorHeading.addView(label("Luau", 11, 0xFF94A0C2, true));
        page.addView(editorHeading);

        scriptEditor = new EditText(this);
        scriptEditor.setGravity(Gravity.TOP | Gravity.START);
        scriptEditor.setTextColor(0xFFE7EAF7);
        scriptEditor.setHintTextColor(0xFF7581A4);
        scriptEditor.setHint("-- Start writing a server script...");
        scriptEditor.setTextSize(14);
        scriptEditor.setTypeface(Typeface.MONOSPACE);
        scriptEditor.setPadding(dp(13), dp(13), dp(13), dp(16));
        scriptEditor.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        scriptEditor.setHorizontallyScrolling(true);
        scriptEditor.setBackground(roundRect(0xFF141B31, 0xFF2C3655, 12));
        scriptEditor.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                status.setText("Draft auto-saved on this device");
                handler.removeCallbacks(autosave);
                handler.postDelayed(autosave, 500);
            }

            @Override
            public void afterTextChanged(android.text.Editable value) {}
        });
        LinearLayout.LayoutParams editorParams = new LinearLayout.LayoutParams(-1, 0, 1);
        editorParams.topMargin = dp(2);
        editorParams.bottomMargin = dp(10);
        page.addView(scriptEditor, editorParams);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        status = label("Ready • saved on device", 11, 0xFF9BA7CC, false);
        status.setMaxLines(2);
        status.setEllipsize(TextUtils.TruncateAt.END);
        footer.addView(status, new LinearLayout.LayoutParams(0, -2, 1));

        Button publishButton = primaryButton("Publish");
        publishButton.setOnClickListener(view -> showPublishDialog());
        LinearLayout.LayoutParams publishParams = new LinearLayout.LayoutParams(dp(118), dp(46));
        publishParams.leftMargin = dp(8);
        footer.addView(publishButton, publishParams);
        page.addView(footer);
        return page;
    }

    private void showTemplates(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add("Basic server script");
        menu.getMenu().add("Obby checkpoints");
        menu.getMenu().add("Coin pickup");
        menu.getMenu().add("Speed pad");
        menu.setOnMenuItemClickListener(item -> {
            scriptEditor.setText(templateFor(item.getTitle().toString()));
            scriptEditor.setSelection(scriptEditor.length());
            return true;
        });
        menu.show();
    }

    private String templateFor(String name) {
        switch (name) {
            case "Obby checkpoints":
                return "-- Small self-contained obby with five checkpoints\n"
                        + "local Players = game:GetService(\"Players\")\n"
                        + "local folder = Instance.new(\"Folder\")\n"
                        + "folder.Name = \"Checkpoints\"\n"
                        + "folder.Parent = workspace\n"
                        + "local current = {}\n\n"
                        + "for index = 1, 5 do\n"
                        + "\tlocal checkpoint = Instance.new(\"Part\")\n"
                        + "\tcheckpoint.Name = tostring(index)\n"
                        + "\tcheckpoint.Size = Vector3.new(12, 1, 12)\n"
                        + "\tcheckpoint.Position = Vector3.new(0, 2, index * 36)\n"
                        + "\tcheckpoint.Anchored = true\n"
                        + "\tcheckpoint.Material = Enum.Material.Neon\n"
                        + "\tcheckpoint.Color = Color3.fromRGB(70, 190, 160)\n"
                        + "\tcheckpoint.Parent = folder\n"
                        + "\tcheckpoint.Touched:Connect(function(hit)\n"
                        + "\t\tlocal player = Players:GetPlayerFromCharacter(hit.Parent)\n"
                        + "\t\tif player then current[player] = checkpoint.Position end\n"
                        + "\tend)\n"
                        + "end\n\n"
                        + "Players.PlayerAdded:Connect(function(player)\n"
                        + "\tplayer.CharacterAdded:Connect(function(character)\n"
                        + "\t\ttask.wait(0.1)\n"
                        + "\t\tlocal position = current[player]\n"
                        + "\t\tif position then character:PivotTo(CFrame.new(position + Vector3.new(0, 5, 0))) end\n"
                        + "\tend)\n"
                        + "end)\n";
            case "Coin pickup":
                return "-- Creates coins that players can collect\n"
                        + "local Players = game:GetService(\"Players\")\n"
                        + "local folder = Instance.new(\"Folder\")\n"
                        + "folder.Name = \"Coins\"\n"
                        + "folder.Parent = workspace\n\n"
                        + "for index = 1, 12 do\n"
                        + "\tlocal coin = Instance.new(\"Part\")\n"
                        + "\tcoin.Name = \"Coin\"\n"
                        + "\tcoin.Shape = Enum.PartType.Ball\n"
                        + "\tcoin.Size = Vector3.new(2, 2, 2)\n"
                        + "\tcoin.Position = Vector3.new((index % 4) * 8 - 12, 4, math.floor(index / 4) * 12)\n"
                        + "\tcoin.Anchored = true\n"
                        + "\tcoin.CanCollide = false\n"
                        + "\tcoin.Material = Enum.Material.Neon\n"
                        + "\tcoin.Color = Color3.fromRGB(255, 202, 66)\n"
                        + "\tcoin.Parent = folder\n"
                        + "\tlocal collected = false\n"
                        + "\tcoin.Touched:Connect(function(hit)\n"
                        + "\t\tif collected then return end\n"
                        + "\t\tlocal player = Players:GetPlayerFromCharacter(hit.Parent)\n"
                        + "\t\tif not player then return end\n"
                        + "\t\tcollected = true\n"
                        + "\t\tplayer:SetAttribute(\"Coins\", (player:GetAttribute(\"Coins\") or 0) + 1)\n"
                        + "\t\tcoin:Destroy()\n"
                        + "\tend)\n"
                        + "end\n";
            case "Speed pad":
                return "-- Creates a pad that gives a temporary speed boost\n"
                        + "local pad = Instance.new(\"Part\")\n"
                        + "pad.Name = \"SpeedPad\"\n"
                        + "pad.Size = Vector3.new(14, 1, 14)\n"
                        + "pad.Position = Vector3.new(0, 1, 20)\n"
                        + "pad.Anchored = true\n"
                        + "pad.Material = Enum.Material.Neon\n"
                        + "pad.Color = Color3.fromRGB(115, 105, 255)\n"
                        + "pad.Parent = workspace\n"
                        + "local active = {}\n\n"
                        + "pad.Touched:Connect(function(hit)\n"
                        + "\tlocal character = hit.Parent\n"
                        + "\tlocal humanoid = character and character:FindFirstChildOfClass(\"Humanoid\")\n"
                        + "\tif not humanoid or active[humanoid] then return end\n"
                        + "\tactive[humanoid] = true\n"
                        + "\tlocal oldSpeed = humanoid.WalkSpeed\n"
                        + "\thumanoid.WalkSpeed = 28\n"
                        + "\ttask.delay(4, function()\n"
                        + "\t\tif humanoid.Parent then humanoid.WalkSpeed = oldSpeed end\n"
                        + "\t\tactive[humanoid] = nil\n"
                        + "\tend)\n"
                        + "end)\n";
            default:
                return DEFAULT_SCRIPT;
        }
    }

    private void showPublishDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        form.setPadding(pad, dp(8), pad, 0);

        EditText universeId = formField("Universe ID", InputType.TYPE_CLASS_NUMBER);
        EditText placeId = formField("Place ID", InputType.TYPE_CLASS_NUMBER);
        EditText apiKey = formField("Roblox Open Cloud API key",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(universeId);
        form.addView(placeId);
        form.addView(apiKey);

        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        universeId.setText(prefs.getString("universe_id", ""));
        placeId.setText(prefs.getString("place_id", ""));
        try {
            apiKey.setText(keyVault.read());
        } catch (Exception exception) {
            setStatus("API key lokal tidak dapat dibuka. Masukkan kembali key.");
        }

        TextView note = label("Rostudio mengirim file place langsung ke Roblox Open Cloud. "
                + "API key dienkripsi di perangkat dan tidak dimasukkan ke source code.",
                12, 0xFF9BA7CC, false);
        note.setPadding(0, dp(5), 0, 0);
        form.addView(note);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Publish to Roblox")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Publish", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String universe = universeId.getText().toString().trim();
                    String place = placeId.getText().toString().trim();
                    String key = apiKey.getText().toString().trim();
                    if (!isDigits(universe) || !isDigits(place)) {
                        setStatus("Masukkan Universe ID dan Place ID numerik.");
                        return;
                    }
                    if (key.isEmpty()) {
                        setStatus("API key Open Cloud wajib diisi.");
                        return;
                    }
                    try {
                        keyVault.save(key);
                    } catch (Exception exception) {
                        setStatus("Tidak dapat menyimpan API key terenkripsi.");
                        return;
                    }
                    prefs.edit().putString("universe_id", universe)
                            .putString("place_id", place).apply();
                    dialog.dismiss();
                    publish(universe, place, key);
                }));
        dialog.show();
    }

    private void publish(String universeId, String placeId, String apiKey) {
        String script = scriptEditor.getText().toString();
        if (script.trim().isEmpty()) {
            setStatus("Tambahkan script sebelum publish.");
            return;
        }
        String name = projectName.getText().toString().trim();
        if (name.isEmpty()) {
            name = "Main";
        }
        String scriptName = name.replaceAll("[^A-Za-z0-9_]", "");
        if (scriptName.isEmpty()) {
            scriptName = "Main";
        }
        final String finalScriptName = scriptName + "Server";
        final byte[] placeFile = PlaceFileBuilder.build(finalScriptName, script);
        setStatus("Mengirim place ke Roblox Open Cloud...");
        publisherExecutor.execute(() -> {
            try {
                RobloxPublisher.publish(universeId, placeId, apiKey, placeFile);
                runOnUiThread(() -> setStatus("Publish berhasil. Periksa versi place di Creator Hub."));
            } catch (Exception exception) {
                String message = exception.getMessage();
                if (message == null || message.trim().isEmpty()) {
                    message = "Koneksi publish gagal.";
                }
                final String error = message;
                runOnUiThread(() -> setStatus(error));
            }
        });
    }

    private EditText formField(String hint, int inputType) {
        EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setTextSize(14);
        field.setTextColor(Color.WHITE);
        field.setHintTextColor(0xFF7D89AA);
        field.setHint(hint);
        field.setInputType(inputType);
        field.setPadding(dp(10), 0, dp(10), 0);
        field.setBackground(roundRect(0xFF202944, 0xFF303A5B, 8));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(46));
        params.topMargin = dp(9);
        field.setLayoutParams(params);
        return field;
    }

    private boolean isDigits(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private void setStatus(String message) {
        status.setText(message);
    }

    private void saveScript() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, "Main.server.lua");
        startActivityForResult(intent, REQUEST_SAVE);
    }

    private void openScript() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_OPEN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        try {
            if (requestCode == REQUEST_SAVE) {
                try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                    if (output == null) {
                        throw new IllegalStateException("File tujuan tidak bisa dibuka.");
                    }
                    output.write(scriptEditor.getText().toString().getBytes(StandardCharsets.UTF_8));
                }
                setStatus("Script diekspor sebagai file .lua.");
            } else if (requestCode == REQUEST_OPEN) {
                try (InputStream input = getContentResolver().openInputStream(uri);
                     ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    if (input == null) {
                        throw new IllegalStateException("File tidak bisa dibuka.");
                    }
                    byte[] buffer = new byte[2048];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                    scriptEditor.setText(output.toString("UTF-8"));
                    setStatus("Script dibuka. Draft tersimpan lokal.");
                }
            }
        } catch (Exception exception) {
            setStatus("File gagal diproses: " + exception.getMessage());
        }
    }

    private void restoreDraft() {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        projectName.setText(prefs.getString("name", "My Game"));
        scriptEditor.setText(prefs.getString("script", DEFAULT_SCRIPT));
        status.setText("Draft tersimpan di perangkat");
    }

    private void saveDraft() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString("name", projectName.getText().toString())
                .putString("script", scriptEditor.getText().toString())
                .apply();
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(autosave);
        saveDraft();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        publisherExecutor.shutdownNow();
        super.onDestroy();
    }

    private Button smallButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(12);
        button.setTextColor(0xFFE9ECFA);
        button.setAllCaps(false);
        button.setPadding(dp(5), 0, dp(5), 0);
        button.setBackground(roundRect(0xFF252E49, 0xFF343E61, 9));
        return button;
    }

    private Button primaryButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(0xFF101629);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setBackground(roundRect(0xFF75E4D0, 0xFF75E4D0, 12));
        return button;
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private GradientDrawable roundRect(int fill, int stroke, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radiusDp));
        shape.setStroke(dp(1), stroke);
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
