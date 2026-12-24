local HttpService = game:GetService("HttpService")

local RostudioAI = {}

function RostudioAI.Generate(prompt, config)
	if not prompt or prompt:match("^%s*$") then
		return nil, "Prompt tidak boleh kosong."
	end

	local apiKey = config.apiKey
	local endpoint = config.endpoint
	local model = config.model

	if not apiKey or apiKey:match("^%s*$") then
		return nil, "API key belum dikonfigurasi."
	end

	if not endpoint or endpoint:match("^%s*$") then
		return nil, "Endpoint API belum dikonfigurasi."
	end

	local systemPrompt = table.concat({
		"Anda adalah asisten pembuatan game Roblox.",
		"Tulis hanya Luau yang valid untuk Roblox Studio.",
		"Gunakan API Roblox modern dan hindari API lama atau tidak aman.",
		"Jangan sertakan penjelasan, markdown, atau komentar pembuka.",
		"Hasil harus dapat dipasang sebagai Script, LocalScript, atau ModuleScript.",
	}, " ")

	local body = HttpService:JSONEncode({
		model = model,
		messages = {
			{ role = "system", content = systemPrompt },
			{ role = "user", content = prompt },
		},
		temperature = 0.2,
	})

	local success, result = pcall(function()
		return HttpService:RequestAsync({
			Url = endpoint,
			Method = "POST",
			Headers = {
				["Authorization"] = "Bearer " .. apiKey,
				["Content-Type"] = "application/json",
				["Accept"] = "application/json",
			},
			Body = body,
		})
	end)

	if not success then
		return nil, "Permintaan jaringan gagal: " .. tostring(result)
	end

	if not result.Success then
		local bodyText = result.Body or ""
		return nil, string.format("API gagal (HTTP %d): %s", result.StatusCode, bodyText)
	end

	local decodeSuccess, decoded = pcall(function()
		return HttpService:JSONDecode(result.Body)
	end)

	if not decodeSuccess then
		return nil, "Respons API bukan JSON yang valid."
	end

	local content
	if decoded.choices and decoded.choices[1] then
		if decoded.choices[1].message then
			content = decoded.choices[1].message.content
		else
			content = decoded.choices[1].text
		end
	elseif decoded.output_text then
		content = decoded.output_text
	end

	if not content or content:match("^%s*$") then
		return nil, "API tidak mengembalikan hasil script."
	end

	content = content:gsub("^```[^\n]*\n?", "")
	content = content:gsub("\n```%s*$", "")
	return content
end

return RostudioAI
