import { useState } from 'react';
import {
  User,
  Lock,
  Users,
  LogIn,
  ChevronDown,
  Eye,
  EyeOff,
} from 'lucide-react';

export default function Login() {
  const [showPassword, setShowPassword] = useState(false);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('');

  function handleLogin() {
    if (!email || !password || !role) {
      alert('Por favor completa todos los campos.');
      return;
    }
    alert('Iniciando sesión como: ' + role);
  }

  return (
    <div className="min-h-screen bg-[#e8edf5] flex items-center justify-center p-6">
      <div
        className="flex w-full max-w-[900px] min-h-[580px] rounded-[20px] overflow-hidden"
        style={{ boxShadow: '0 24px 80px rgba(10,31,92,0.18)' }}
      >
        {/* Left panel */}
        <div
          className="flex-1 flex flex-col justify-between p-10 relative overflow-hidden"
          style={{
            background: 'linear-gradient(160deg, #0a1f5c 0%, #1a3a8a 40%, #2952b3 70%, #3b6fd4 100%)',
          }}
        >
          {/* decorative circles */}
          <div
            className="absolute rounded-full pointer-events-none"
            style={{
              top: -80, left: -80,
              width: 320, height: 320,
              background: 'rgba(255,255,255,0.04)',
            }}
          />
          <div
            className="absolute rounded-full pointer-events-none"
            style={{
              bottom: -100, right: -60,
              width: 400, height: 400,
              background: 'rgba(255,255,255,0.05)',
            }}
          />

          {/* Logo */}
          <div className="flex items-center gap-3 z-10">
            <div
              className="w-11 h-11 rounded-[10px] flex items-center justify-center"
              style={{
                background: 'rgba(255,255,255,0.15)',
                border: '1px solid rgba(255,255,255,0.25)',
              }}
            >
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                <circle cx="12" cy="12" r="4" stroke="white" strokeWidth="1.5" />
                <circle cx="12" cy="12" r="9" stroke="white" strokeWidth="1.5" strokeDasharray="3 2" />
                <line x1="12" y1="3" x2="12" y2="7" stroke="white" strokeWidth="1.5" strokeLinecap="round" />
                <line x1="12" y1="17" x2="12" y2="21" stroke="white" strokeWidth="1.5" strokeLinecap="round" />
                <line x1="3" y1="12" x2="7" y2="12" stroke="white" strokeWidth="1.5" strokeLinecap="round" />
                <line x1="17" y1="12" x2="21" y2="12" stroke="white" strokeWidth="1.5" strokeLinecap="round" />
              </svg>
            </div>
            <span
              className="text-white text-[15px] font-medium tracking-[0.08em]"
              style={{ opacity: 0.9 }}
            >
              SIGCAO
            </span>
          </div>

          {/* Hero */}
          <div className="z-10">
            <span
              className="inline-block text-[11px] font-medium tracking-[0.15em] uppercase px-3 py-1 rounded-full mb-5"
              style={{
                background: 'rgba(255,255,255,0.12)',
                border: '1px solid rgba(255,255,255,0.2)',
                color: 'rgba(255,255,255,0.85)',
              }}
            >
              Sistema Optométrico
            </span>
            <h1
              className="text-[52px] font-bold text-white leading-[1.05] tracking-[-0.02em] mb-4"
            >
              Gestión<br />Integral<br />Óptica
            </h1>
            <p
              className="text-[13px] font-normal uppercase tracking-[0.02em] leading-relaxed max-w-[220px]"
              style={{ color: 'rgba(255,255,255,0.6)' }}
            >
              Sistema de gestión y administración para el sector optométrico
            </p>
          </div>

          {/* Stats */}
          <div className="flex gap-6 z-10">
            {[
              { num: '5', label: 'Roles' },
              { num: '360°', label: 'Cobertura' },
              { num: 'v2.0', label: 'Versión' },
            ].map((s) => (
              <div
                key={s.label}
                className="pl-3"
                style={{ borderLeft: '2px solid rgba(255,255,255,0.2)' }}
              >
                <div className="text-[22px] font-bold text-white">{s.num}</div>
                <div
                  className="text-[11px] uppercase tracking-[0.1em]"
                  style={{ color: 'rgba(255,255,255,0.5)' }}
                >
                  {s.label}
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Right panel */}
        <div className="w-[420px] bg-[#f5f7fa] flex flex-col justify-center px-10 py-12">
          <div className="mb-9">
            <p className="text-[12px] font-semibold tracking-[0.15em] uppercase text-[#2952b3] mb-2">
              Bienvenido de nuevo
            </p>
            <h2 className="text-[28px] font-bold text-[#0a1f5c] mb-1">Iniciar Sesión</h2>
            <p className="text-[13px] text-[#7a8ba6]">Ingresa tus credenciales para continuar</p>
          </div>

          {/* Email */}
          <div className="mb-[18px]">
            <label className="block text-[11px] font-semibold tracking-[0.12em] uppercase text-[#4a5e7a] mb-[7px]">
              Usuario
            </label>
            <div className="relative">
              <span className="absolute left-[14px] top-1/2 -translate-y-1/2 text-[#8da0ba] flex items-center pointer-events-none">
                <User size={16} strokeWidth={1.8} />
              </span>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="correo@ejemplo.com"
                className="w-full h-12 bg-white border border-[#dce5f0] rounded-[10px] pl-[42px] pr-4 text-[14px] text-[#1a2e50] outline-none transition-all placeholder:text-[#b0bfd0] focus:border-[#2952b3] focus:shadow-[0_0_0_3px_rgba(41,82,179,0.1)]"
                style={{ borderWidth: '1.5px' }}
              />
            </div>
          </div>

          {/* Password */}
          <div className="mb-[18px]">
            <label className="block text-[11px] font-semibold tracking-[0.12em] uppercase text-[#4a5e7a] mb-[7px]">
              Contraseña
            </label>
            <div className="relative">
              <span className="absolute left-[14px] top-1/2 -translate-y-1/2 text-[#8da0ba] flex items-center pointer-events-none">
                <Lock size={16} strokeWidth={1.8} />
              </span>
              <input
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                className="w-full h-12 bg-white border border-[#dce5f0] rounded-[10px] pl-[42px] pr-16 text-[14px] text-[#1a2e50] outline-none transition-all placeholder:text-[#b0bfd0] focus:border-[#2952b3] focus:shadow-[0_0_0_3px_rgba(41,82,179,0.1)]"
                style={{ borderWidth: '1.5px' }}
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-[14px] top-1/2 -translate-y-1/2 text-[#8da0ba] flex items-center"
              >
                {showPassword ? <EyeOff size={16} strokeWidth={1.8} /> : <Eye size={16} strokeWidth={1.8} />}
              </button>
            </div>
          </div>

          {/* Role */}
          <div className="mb-[18px]">
            <label className="block text-[11px] font-semibold tracking-[0.12em] uppercase text-[#4a5e7a] mb-[7px]">
              Rol
            </label>
            <div className="relative">
              <span className="absolute left-[14px] top-1/2 -translate-y-1/2 text-[#8da0ba] flex items-center pointer-events-none">
                <Users size={16} strokeWidth={1.8} />
              </span>
              <select
                value={role}
                onChange={(e) => setRole(e.target.value)}
                className="w-full h-12 bg-white border border-[#dce5f0] rounded-[10px] pl-[42px] pr-10 text-[14px] text-[#1a2e50] outline-none appearance-none cursor-pointer transition-all focus:border-[#2952b3] focus:shadow-[0_0_0_3px_rgba(41,82,179,0.1)]"
                style={{ borderWidth: '1.5px' }}
              >
                <option value="" disabled>Selecciona tu rol</option>
                <option value="adminA1">AdminA1 — Jefe</option>
                <option value="adminA2">AdminA2 — Encargado de Sucursal</option>
                <option value="optometrista">Optometrista</option>
                <option value="asesorVentas">Asesor de Ventas</option>
                <option value="tecnicoBiselado">Técnico Biselado</option>
              </select>
              <span className="absolute right-[14px] top-1/2 -translate-y-1/2 text-[#8da0ba] pointer-events-none">
                <ChevronDown size={14} strokeWidth={2.5} />
              </span>
            </div>
          </div>

          {/* Submit */}
          <button
            type="button"
            onClick={handleLogin}
            className="w-full h-[50px] text-white rounded-[10px] text-[15px] font-semibold tracking-[0.08em] mt-2 flex items-center justify-center gap-2 transition-all hover:opacity-90 hover:-translate-y-px active:translate-y-0"
            style={{
              background: 'linear-gradient(135deg, #1a3a8a 0%, #2952b3 100%)',
              border: 'none',
            }}
          >
            <LogIn size={16} strokeWidth={2} />
            Iniciar Sesión
          </button>

          <div className="text-center mt-5">
            <button className="text-[13px] text-[#2952b3] bg-transparent border-none cursor-pointer hover:underline">
              ¿Olvidaste tu contraseña?
            </button>
          </div>

          <div className="h-px bg-[#e0e8f4] my-5" />

          <div className="flex flex-wrap gap-[6px] justify-center">
            {['AdminA1', 'AdminA2', 'Optometrista', 'Asesor Ventas', 'Téc. Biselado'].map((r) => (
              <span
                key={r}
                className="text-[11px] font-medium text-[#5a7299] bg-[#e8eef8] rounded-full px-[10px] py-[3px]"
              >
                {r}
              </span>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
