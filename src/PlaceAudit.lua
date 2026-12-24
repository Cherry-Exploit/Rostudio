local PlaceAudit = {}

function PlaceAudit.Run()
	local descendants = game:GetDescendants()
	local counts = {
		parts = 0,
		meshes = 0,
		lights = 0,
		particles = 0,
		sounds = 0,
		animations = 0,
	}

	for _, instance in ipairs(descendants) do
		if instance:IsA("MeshPart") then
			counts.meshes += 1
		end
		if instance:IsA("BasePart") then
			counts.parts += 1
		end

		if instance:IsA("Light") then
			counts.lights += 1
		elseif instance:IsA("ParticleEmitter") then
			counts.particles += 1
		elseif instance:IsA("Sound") then
			counts.sounds += 1
		elseif instance:IsA("Animation") then
			counts.animations += 1
		end
	end

	local warnings = {}
	if counts.parts > 1500 then
		table.insert(warnings, "Banyak BasePart (" .. counts.parts .. "); pertimbangkan MeshPart atau streaming.")
	end
	if counts.meshes > 500 then
		table.insert(warnings, "MeshPart tinggi (" .. counts.meshes .. "); gabungkan mesh statis.")
	end
	if counts.lights > 100 then
		table.insert(warnings, "Terlalu banyak cahaya (" .. counts.lights .. "); batasi dynamic lights.")
	end
	if counts.particles > 100 then
		table.insert(warnings, "ParticleEmitter tinggi (" .. counts.particles .. "); aktifkan LOD.")
	end
	if counts.sounds > 100 then
		table.insert(warnings, "Sound tinggi (" .. counts.sounds .. "); batasi instansi audio.")
	end
	if not workspace.StreamingEnabled then
	table.insert(warnings, "Streaming belum aktif; aktifkan untuk place besar.")
	end
	if #warnings == 0 then
		table.insert(warnings, "Tidak ditemukan masalah kasat mata pada ukuran place.")
	end

	return counts, warnings
end

return PlaceAudit
