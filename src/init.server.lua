local Selection = game:GetService("Selection")
local StudioService = game:GetService("StudioService")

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
	520,
	320,
	420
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
