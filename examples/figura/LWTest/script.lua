-- Local diagnostics only. Leaves the player model untouched.
if not host:isHost() then return end
local timer = 0
local function readWind()
   if not livingwind then return "LW Test | Figura loaded, Living Wind API missing" end
   local g = livingwind:getVector()
   local l = livingwind:getLocalVector()
   return string.format("LW %.0f deg | Global %.2f | Local %.2f | X %.2f Z %.2f | Gust %.2f",
      livingwind:getDirection(), livingwind:getStrength(), livingwind:getLocalStrength(),
      l.x, l.z, livingwind:getGust()) .. ((g.x ~= g.x or g.z ~= g.z) and " INVALID" or "")
end
events.TICK:register(function()
   if timer == 0 then
      local ok, text = pcall(readWind)
      if not ok then text = "LW API error | " .. tostring(text) end
      host:setActionbar(text, false)
   end
   timer = (timer + 1) % 5
end)
