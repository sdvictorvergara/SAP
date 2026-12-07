import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { API } from '../../api.js'
import loginLogo from '../../assets/login-logo.png'
import SocialFooter from '../../components/SocialFooter/SocialFooter.jsx'
import '../Login/Login.css'

export default function Register() {
  const navigate = useNavigate()
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    const form = new FormData(e.target)
    const name = form.get('name').trim()
    const email = form.get('email').trim()
    const password = form.get('password')
    if (!name || !email || !password) return setError('Rellena todos los campos.')

    let res
    try {
      res = await fetch(`${API}/api/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, password }),
      })
    } catch {
      return setError('No se pudo conectar con el servidor. Inténtalo más tarde.')
    }
    if (res.status === 409) return setError('El usuario o el email ya existen.')
    if (!res.ok) return setError('No se pudo crear la cuenta.')
    localStorage.setItem('user', JSON.stringify(await res.json()))
    navigate('/')
  }

  return (
    <div className="login">
      <div className="login__brand">
        <img src={loginLogo} alt="Logo" />
      </div>

      <form className="login__form" onSubmit={handleSubmit}>
        <label className="login__input">
          <i className="bi bi-person" aria-hidden="true" />
          <input type="text" name="name" aria-label="Usuario" placeholder="Your User" autoComplete="username" />
        </label>

        <label className="login__input">
          <i className="bi bi-envelope" aria-hidden="true" />
          <input type="email" name="email" aria-label="Email" placeholder="Your email" autoComplete="email" />
        </label>

        <label className="login__input">
          <i className="bi bi-lock" aria-hidden="true" />
          <input type="password" name="password" aria-label="Contraseña" placeholder="Your password" autoComplete="new-password" />
        </label>

        {error && <p className="login__error" role="alert">{error}</p>}

        <button type="submit" className="login__submit">Register</button>
        <Link to="/login" className="login__forgot">Back to login</Link>
      </form>

      <SocialFooter />
    </div>
  )
}
