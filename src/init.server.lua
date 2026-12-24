local Selection = game:GetService("Selection")
local StudioService = game:GetService("StudioService")
local ServerScriptService = game:GetService("ServerScriptService")

local AI = require(script.Parent:WaitForChild("RostudioAI"))
local PlaceAudit = require(script.Parent:WaitForChild("PlaceAudit"))

local TOOLBAR_NAME = "Rostudio"
local TITLE = "Rostudio"

local toolbar = plugin:CreateToolbar(TOOLBAR_NAME)
local toggleButton = toolbar:CreateButton(
	"Open Rostudio",
	"Publish and manage the current Roblox place",
	"rbxasset://textures/ui/LuaApp/icons/IconOn.png"
)

local widgetInfo = DockWidgetPluginGuiInfo.new(
	Enum.InitialDockState.Right,
	true,
	false,
	420,
	700,
	320,
	620
)

local widget = plugin:CreateDockWidgetPluginGui("RostudioMainWidget", widgetInfo)
widget.Title = TITLE

local screen = Instance.new("ScreenGui")
screen.Name = "Rostudio"
screen.ResetOnSpawn = false
screen.Parent = widget

local root = Instance.new("Frame")
root.Name = "Root"
root.Size = UDim2.fromScale(1, 1)
root.BackgroundColor3 = Color3.fromRGB(24, 24, 28)
root.BorderSizePixel = 0
root.Parent = screen

local rootPadding = Instance.new("UIPadding")
rootPadding.PaddingTop = UDim.new(0, 16)
rootPadding.PaddingBottom = UDim.new(0, 16)
rootPadding.PaddingLeft = UDim.new(0, 16)
rootPadding.PaddingRight = UDim.new(0, 16)
rootPadding.Parent = root

local layout = Instance.new("UIListLayout")
layout.Padding = UDim.new(0, 12)
layout.HorizontalAlignment = Enum.HorizontalAlignment.Center
layout.SortOrder = Enum.SortOrder.LayoutOrder
layout.Parent = root

local title = Instance.new("TextLabel")
title.Name = "Title"
title.LayoutOrder = 1
title.Size = UDim2.new(1, 0, 0, 42)
title.BackgroundTransparency = 1
title.Font = Enum.Font.GothamBold
title.Text = "Rostudio"
title.TextSize = 24
title.TextColor3 = Color3.fromRGB(245, 245, 247)
title.TextXAlignment = Enum.TextXAlignment.Left
title.Parent = root

local subtitle = Instance.new("TextLabel")
subtitle.Name = "Subtitle"
subtitle.LayoutOrder = 2
subtitle.Size = UDim2.new(1, 0, 0, 36)
subtitle.BackgroundTransparency = 1
subtitle.Font = Enum.Font.Gotham
subtitle.Text = "Kelola dan publikasikan place dari akun Roblox Studio aktif."
subtitle.TextSize = 14
subtitle.TextColor3 = Color3.fromRGB(180, 180, 188)
subtitle.TextXAlignment = Enum.TextXAlignment.Left
subtitle.TextWrapped = true
subtitle.Parent = root

local status = Instance.new("TextLabel")
status.Name = "Status"
status.LayoutOrder = 3
status.Size = UDim2.new(1, 0, 0, 56)
status.BackgroundColor3 = Color3.fromRGB(32, 32, 38)
status.BorderSizePixel = 0
status.Font = Enum.Font.Gotham
status.Text = "Siap"
status.TextSize = 14
status.TextColor3 = Color3.fromRGB(220, 220, 224)
status.TextXAlignment = Enum.TextXAlignment.Left
status.Parent = root

local statusPadding = Instance.new("UIPadding")
statusPadding.PaddingLeft = UDim.new(0, 12)
statusPadding.PaddingRight = UDim.new(0, 12)
statusPadding.Parent = status

local statusCorner = Instance.new("UICorner")
statusCorner.CornerRadius = UDim.new(0, 8)
statusCorner.Parent = status

local function makeButton(name, text, layoutOrder)
	local button = Instance.new("TextButton")
	button.Name = name
	button.LayoutOrder = layoutOrder
	button.Size = UDim2.new(1, 0, 0, 44)
	button.BackgroundColor3 = Color3.fromRGB(56, 88, 232)
	button.BorderSizePixel = 0
	button.AutoButtonColor = true
	button.Font = Enum.Font.GothamMedium
	button.Text = text
	button.TextSize = 15
	button.TextColor3 = Color3.new(1, 1, 1)
	button.Parent = root

	local corner = Instance.new("UICorner")
	corner.CornerRadius = UDim.new(0, 8)
	corner.Parent = button

	return button
end

local function makeTextBox(name, placeholder, text, layoutOrder, isMultiline)
	local box = Instance.new("TextBox")
	box.Name = name
	box.LayoutOrder = layoutOrder
	box.Size = isMultiline and UDim2.new(1, 0, 0, 92) or UDim2.new(1, 0, 0, 38)
	box.BackgroundColor3 = Color3.fromRGB(32, 32, 38)
	box.BorderSizePixel = 0
	box.ClearTextOnFocus = false
	box.MultiLine = isMultiline or false
	box.TextWrapped = isMultiline or false
	box.TextXAlignment = Enum.TextXAlignment.Left
	box.TextYAlignment = isMultiline and Enum.TextYAlignment.Top or Enum.TextYAlignment.Center
	box.Font = Enum.Font.Code
	box.Text = text
	box.PlaceholderText = placeholder
	box.TextSize = 12
	box.TextColor3 = Color3.fromRGB(235, 235, 240)
	box.Parent = root

	local padding = Instance.new("UIPadding")
	padding.PaddingTop = UDim.new(0, isMultiline and 8 or 0)
	padding.PaddingBottom = UDim.new(0, isMultiline and 8 or 0)
	padding.PaddingLeft = UDim.new(0, 10)
	padding.PaddingRight = UDim.new(0, 10)
	padding.Parent = box

	local corner = Instance.new("UICorner")
	corner.CornerRadius = UDim.new(0, 8)
	corner.Parent = box

	return box
end

local publishButton = makeButton("Publish", "Publikasikan place saat ini", 4)
local saveButton = makeButton("SaveAs", "Simpan sebagai place baru", 5)
saveButton.BackgroundColor3 = Color3.fromRGB(46, 46, 54)

local selectionLabel = Instance.new("TextLabel")
selectionLabel.Name = "Selection"
selectionLabel.LayoutOrder = 6
selectionLabel.Size = UDim2.new(1, 0, 0, 36)
selectionLabel.BackgroundTransparency = 1
selectionLabel.Font = Enum.Font.Gotham
selectionLabel.TextSize = 13
selectionLabel.TextColor3 = Color3.fromRGB(180, 180, 188)
selectionLabel.TextXAlignment = Enum.TextXAlignment.Left
selectionLabel.Text = "0 objek dipilih"
selectionLabel.Parent = root

local endpoint = makeTextBox(
	"Endpoint",
	"https://api.openai.com/v1/chat/completions",
	plugin:GetSetting("RostudioAIEndpoint") or "https://api.openai.com/v1/chat/completions",
	7,
	false
)
local model = makeTextBox(
	"Model",
	"Model, misalnya gpt-4o-mini",
	plugin:GetSetting("RostudioAIModel") or "gpt-4o-mini",
	8,
	false
)
local apiKey = makeTextBox(
	"APIKey",
	"API key disimpan lokal di plugin",
	plugin:GetSetting("RostudioAIKey") or "",
	9,
	false
)
apiKey.TextTransparency = 0

local prompt = makeTextBox(
	"AIPrompt",
	"Contoh: buat Script yang memberi checkpoint saat pemain menyentuh bagian...",
	"",
	10,
	true
)

local generateButton = makeButton("GenerateAI", "Generate Script dengan AI", 11)
local insertButton = makeButton("InsertAI", "Masukkan hasil ke ServerScriptService", 12)
insertButton.BackgroundColor3 = Color3.fromRGB(46, 46, 54)
local auditButton = makeButton("AuditPlace", "Audit place untuk perangkat rendah", 13)
auditButton.BackgroundColor3 = Color3.fromRGB(46, 46, 54)

local function setStatus(message)
	status.Text = message
end

local function openPublishDialog()
	local ok, message = pcall(function()
		StudioService:PromptPublishToRoblox()
	end)

	if ok then
		setStatus("Dialog publish Roblox Studio dibuka.")
	else
		setStatus("Tidak dapat membuka publish: " .. tostring(message))
	end
end

publishButton.Activated:Connect(openPublishDialog)

saveButton.Activated:Connect(function()
	local ok, message = pcall(function()
		StudioService:PromptSavePlaceAs()
	end)

	if ok then
		setStatus("Dialog simpan sebagai dibuka.")
	else
		setStatus("Tidak dapat membuka dialog: " .. tostring(message))
	end
end)

local generatedScript = nil

endpoint.FocusLost:Connect(function()
	plugin:SetSetting("RostudioAIEndpoint", endpoint.Text)
end)

model.FocusLost:Connect(function()
	plugin:SetSetting("RostudioAIModel", model.Text)
end)

apiKey.FocusLost:Connect(function()
	plugin:SetSetting("RostudioAIKey", apiKey.Text)
end)

generateButton.Activated:Connect(function()
	generateButton.Active = false
	setStatus("Mengirim prompt ke penyedia AI...")

	task.spawn(function()
		local result, errorMessage = AI.Generate(prompt.Text, {
			endpoint = endpoint.Text,
			model = model.Text,
			apiKey = apiKey.Text,
		})

		if not result then
			generatedScript = nil
			setStatus(errorMessage)
		else
			generatedScript = result
			setStatus("Script berhasil dibuat. Tinjau sebelum dimasukkan.")
			prompt.Text = result
		end

		generateButton.Active = true
	end)
end)

insertButton.Activated:Connect(function()
	if not generatedScript or generatedScript:match("^%s*$") then
		setStatus("Belum ada hasil AI. Generate script terlebih dahulu.")
		return
	end

	local scriptInstance = Instance.new("Script")
	scriptInstance.Name = "RostudioGenerated"
	scriptInstance.Source = generatedScript
	scriptInstance.Parent = ServerScriptService
	Selection:Set({ scriptInstance })
	setStatus("Script dimasukkan ke ServerScriptService.")
end)

auditButton.Activated:Connect(function()
	local counts, warnings = PlaceAudit.Run()
	status.Text = table.concat({
		string.format("Audit: %d Parts, %d Mesh, %d Cahaya", counts.parts, counts.meshes, counts.lights),
		table.concat(warnings, "\n"),
	}, "\n")
end)

Selection.SelectionChanged:Connect(function()
	local count = #Selection:Get()
	selectionLabel.Text = string.format("%d objek dipilih", count)
end)

toggleButton.Click:Connect(function()
	widget.Enabled = not widget.Enabled
end)

widget:GetPropertyChangedSignal("Enabled"):Connect(function()
	toggleButton:SetActive(widget.Enabled)
end)

plugin.Unloading:Connect(function()
	widget.Enabled = false
	screen:Destroy()
end)
