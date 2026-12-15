-- Copy into your Figura avatar. Edit the model paths inside the function below.
-- A viewer without Living Wind keeps the original pose.
if livingwind then
   local parts = {}
   -- Limits are signed degrees of offset from the model's resting pose.
   local function add(part, pitchGain, rollGain, minPitch, maxPitch, minRoll, maxRoll)
      if part then
         parts[#parts+1] = {part=part, pitch=pitchGain, roll=rollGain,
            minX=minPitch, maxX=maxPitch, minZ=minRoll, maxZ=maxRoll}
      end
   end

   events.ENTITY_INIT:register(function()
      local root = models.model
      if not root then return end
      -- Back hair can swing out freely, with only two degrees of inward travel.
      add(root.Head and root.Head.Hair, 25, 32, -50, 2, -40, 40)
      add(root.Body and root.Body.Scarf, 18, 22, -45, 5, -35, 35)
      -- For bangs on the front, try the opposite pitch limits.
      -- add(root.Head and root.Head.Bangs, 8, 8, -2, 20, -10, 10)
   end)

   local response = 0.18 -- 0 to 1. Smaller values make the movement more gradual.
   local prevF, prevS, f, s = 0, 0, 0, 0
   events.TICK:register(function()
      if #parts == 0 then return end
      local v = livingwind:getLocalVector()
      local yaw = math.rad(player:getBodyYaw())
      local sn, cs = math.sin(yaw), math.cos(yaw)
      prevF, prevS = f, s
      f = f + (-v.x * sn + v.z * cs - f) * response
      s = s + ( v.x * cs + v.z * sn - s) * response
   end)

   local function clamp(x, low, high)
      return math.max(low, math.min(high, x))
   end
   events.RENDER:register(function(delta)
      local front = prevF + (f - prevF) * delta
      local side = prevS + (s - prevS) * delta
      for _, p in ipairs(parts) do
         p.part:setOffsetRot(clamp(front * p.pitch, p.minX, p.maxX), 0,
            clamp(side * p.roll, p.minZ, p.maxZ))
      end
   end)
end
