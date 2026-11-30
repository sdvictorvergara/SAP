import { useState } from 'react'
import { Link } from 'react-router-dom'
import ServerCard from '../../components/ServerCard/ServerCard.jsx'
import './Servers.css'

export default function Servers({ servers, setServers, status, reload }) {
    const [text, setText] = useState('')
    const [state, setState] = useState('')
    const [error, setError] = useState('')

    const search = error ? '' : text.trim().toLowerCase()

    const filtered = servers.filter((server) => {
        const matchesText = `${server.name} ${server.ipv4} ${server.ipv6}`.toLowerCase().includes(search)
        const matchesState = !state || server.status === state
        return matchesText && matchesState
    })

    const changeText = (e) => {
        const value = e.target.value
        setText(value)
        setError(/^[\w .:-]*$/.test(value) ? '' : 'Solo se permiten letras, números, espacios y los símbolos . : - _')
    }

    const clearAll = () => {
        setText('')
        setState('')
        setError('')
    }

    let info = `${filtered.length} de ${servers.length} servidores`
    if (status === 'loading') info = 'Cargando servidores…'
    else if (servers.length === 0) info = 'No hay servidores todavía. Pulsa «Añadir» para crear uno.'
    else if (filtered.length === 0) info = 'Ningún servidor coincide con los filtros. Prueba con otro texto o quita algún filtro.'

    return (
        <main className="page servers-page">
            <form className="servers-filters" role="search" onSubmit={(e) => e.preventDefault()}>
                <div className="servers-filters__field">
                    <label htmlFor="filter-text">Nombre o IP</label>
                    <input
                        id="filter-text"
                        type="text"
                        value={text}
                        onChange={changeText}
                        maxLength={50}
                        placeholder="Ej: servidor1 o 192.168.1.10"
                        aria-invalid={error ? 'true' : 'false'}
                        aria-describedby="filter-error"
                    />
                </div>

                <div className="servers-filters__field">
                    <label htmlFor="filter-state">Estado</label>
                    <select id="filter-state" value={state} onChange={(e) => setState(e.target.value)}>
                        <option value="">Todos</option>
                        <option value="online">Encendidos</option>
                        <option value="offline">Apagados</option>
                    </select>
                </div>

                <button type="button" className="btn" onClick={clearAll}>Limpiar</button>
            </form>

            <p id="filter-error" className="servers-error servers-filters__error" role="alert">{error}</p>

            {(search || state) && (
                <ul className="servers-chips" aria-label="Filtros activos">
                    {search && (
                        <li className="servers-chips__item">
                            Nombre o IP: {text.trim()}
                            <button onClick={() => setText('')} aria-label="Quitar filtro de nombre o IP">
                                <i className="bi bi-x-lg" />
                            </button>
                        </li>
                    )}
                    {state && (
                        <li className="servers-chips__item">
                            Estado: {state === 'online' ? 'Encendidos' : 'Apagados'}
                            <button onClick={() => setState('')} aria-label="Quitar filtro de estado">
                                <i className="bi bi-x-lg" />
                            </button>
                        </li>
                    )}
                </ul>
            )}

            {status === 'error' ? (
                <p className="servers-info servers-error" role="alert">
                    No se pudieron cargar los servidores. Comprueba tu conexión.{' '}
                    <button className="btn" onClick={reload}>Reintentar</button>
                </p>
            ) : (
                <p className="servers-info" role="status">{info}</p>
            )}

            {filtered.map((server) => (
                <ServerCard key={server.id} server={server} setServers={setServers} />
            ))}

            <Link to="/servers/new" className="fab" title="Añadir servidor">
                <i className="bi bi-plus-lg" />
                <span>Añadir</span>
            </Link>
        </main>
    )
}