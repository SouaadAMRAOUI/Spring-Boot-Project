import { useCallback, useEffect, useState } from 'react';
import { api } from './api';

const PRI = { MUST_HAVE: 'Must have', SHOULD_HAVE: 'Should have', COULD_HAVE: 'Could have', WONT_HAVE: "Won't have" };
const STA = { TODO: 'À faire', IN_PROGRESS: 'En cours', BLOCKED: 'Bloquée', IN_TEST: 'En test', TESTED: 'Testée', DONE: 'Terminée' };
const toReq = (s, patch = {}) => ({
  titre: s.titre, enTantQue: s.enTantQue, jeVeux: s.jeVeux, afinDe: s.afinDe, description: s.description,
  priorite: s.priorite, storyPoints: s.storyPoints, status: s.status, epicId: s.epicId, ...patch,
});
const P = {
  plus: 'M12 5v14M5 12h14',
  edit: 'M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z',
  trash: 'M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6M10 11v6M14 11v6',
  board: 'M3 4h5v16H3zM10 4h5v10h-5zM17 4h4v7h-4z',
  list: 'M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01',
  layers: 'M12 3 2 8l10 5 10-5zM2 13l10 5 10-5',
  folder: 'M3 6a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z',
  close: 'M18 6 6 18M6 6l12 12',
  calendar: 'M4 5h16v15H4zM4 10h16M8 3v4M16 3v4',
};
const Icon = ({ n, s = 16 }) => (
  <svg width={s} height={s} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={P[n]} /></svg>
);
const fmt = (d) => (d ? new Date(d).toLocaleDateString('fr-FR') : '—');

/* ---------- briques communes ---------- */
function Modal({ title, onClose, onSubmit, submitLabel = 'Enregistrer', children }) {
  return (
    <div className="overlay" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <form className="modal" onSubmit={(e) => { e.preventDefault(); onSubmit(); }}>
        <h2>{title}</h2>
        {children}
        <div className="actions">
          <button type="button" className="ghost" onClick={onClose}>Annuler</button>
          <button className="primary">{submitLabel}</button>
        </div>
      </form>
    </div>
  );
}
const Field = ({ label, children }) => <label className="field"><span>{label}</span>{children}</label>;
const Options = ({ map, empty }) => (
  <>{empty && <option value="">{empty}</option>}{Object.entries(map).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</>
);

/* ---------- formulaires ---------- */
function ProjetModal({ onSave, onClose }) {
  const [f, setF] = useState({ titre: '', description: '', dateDebut: '', dateFin: '' });
  const s = (k) => (e) => setF({ ...f, [k]: e.target.value });
  return (
    <Modal title="Nouveau projet" submitLabel="Créer le projet" onClose={onClose}
      onSubmit={() => onSave({ ...f, dateDebut: f.dateDebut || null, dateFin: f.dateFin || null })}>
      <Field label="Titre"><input required autoFocus value={f.titre} onChange={s('titre')} /></Field>
      <Field label="Description"><textarea value={f.description} onChange={s('description')} /></Field>
      <div className="row">
        <Field label="Date de début"><input type="date" value={f.dateDebut} onChange={s('dateDebut')} /></Field>
        <Field label="Date de fin"><input type="date" value={f.dateFin} onChange={s('dateFin')} /></Field>
      </div>
    </Modal>
  );
}

function EpicModal({ epic, onSave, onClose }) {
  const [f, setF] = useState({ titre: epic?.titre ?? '', description: epic?.description ?? '' });
  const s = (k) => (e) => setF({ ...f, [k]: e.target.value });
  return (
    <Modal title={epic ? "Modifier l'epic" : 'Nouvel epic'} onClose={onClose} onSubmit={() => onSave(f)}>
      <Field label="Titre"><input required autoFocus value={f.titre} onChange={s('titre')} /></Field>
      <Field label="Description"><textarea value={f.description} onChange={s('description')} /></Field>
    </Modal>
  );
}

function StoryModal({ story, epics, onSave, onClose }) {
  const [f, setF] = useState({
    titre: '', enTantQue: '', jeVeux: '', afinDe: '', description: '', priorite: 'SHOULD_HAVE',
    storyPoints: 3, status: 'TODO', ...story, epicId: story?.epicId ?? '',
  });
  const s = (k) => (e) => setF({ ...f, [k]: e.target.value });
  return (
    <Modal title={story ? 'Modifier la user story' : 'Nouvelle user story'} onClose={onClose}
      onSubmit={() => onSave({ ...toReq(f), storyPoints: Number(f.storyPoints) || 0, epicId: f.epicId === '' ? null : Number(f.epicId) })}>
      <Field label="Titre"><input required autoFocus value={f.titre} onChange={s('titre')} /></Field>
      <div className="row3">
        <Field label="En tant que"><input value={f.enTantQue ?? ''} onChange={s('enTantQue')} placeholder="utilisateur" /></Field>
        <Field label="Je veux"><input value={f.jeVeux ?? ''} onChange={s('jeVeux')} placeholder="me connecter" /></Field>
        <Field label="Afin de"><input value={f.afinDe ?? ''} onChange={s('afinDe')} placeholder="accéder à mon espace" /></Field>
      </div>
      <Field label="Description"><textarea value={f.description ?? ''} onChange={s('description')} /></Field>
      <div className="row3">
        <Field label="Priorité"><select value={f.priorite} onChange={s('priorite')}><Options map={PRI} /></select></Field>
        <Field label="Statut"><select value={f.status} onChange={s('status')}><Options map={STA} /></select></Field>
        <Field label="Story points"><input type="number" min="0" value={f.storyPoints} onChange={s('storyPoints')} /></Field>
      </div>
      <Field label="Epic">
        <select value={f.epicId} onChange={s('epicId')}><Options map={Object.fromEntries(epics.map((e) => [e.id, e.titre]))} empty="Aucun epic" /></select>
      </Field>
    </Modal>
  );
}

/* ---------- vues ---------- */
function StoryActions({ s, onEdit, onDel }) {
  return (
    <span className="mini">
      <button className="icon" title="Modifier" aria-label="Modifier" onClick={() => onEdit(s)}><Icon n="edit" /></button>
      <button className="icon danger" title="Supprimer" aria-label="Supprimer" onClick={() => onDel(s)}><Icon n="trash" /></button>
    </span>
  );
}

function Board({ stories, epicName, onMove, onEdit, onDel }) {
  const [over, setOver] = useState(null);
  return (
    <div className="board">
      {Object.entries(STA).map(([st, label]) => {
        const items = stories.filter((s) => s.status === st);
        return (
          <section key={st} className={'col' + (over === st ? ' over' : '')}
            onDragOver={(e) => { e.preventDefault(); setOver(st); }} onDragLeave={() => setOver(null)}
            onDrop={(e) => { setOver(null); const s = stories.find((x) => x.id === Number(e.dataTransfer.getData('id'))); if (s && s.status !== st) onMove(s, st); }}>
            <h3>{label} <em>{items.length}</em></h3>
            {items.map((s) => (
              <article key={s.id} className={'card ' + s.priorite} draggable onDragStart={(e) => e.dataTransfer.setData('id', s.id)}>
                <b>{s.titre}</b>
                {s.epicId && <small>{epicName(s.epicId)}</small>}
                <div className="meta"><span className="pts">{s.storyPoints} pts</span><span className="tag">{PRI[s.priorite]}</span></div>
                <StoryActions s={s} onEdit={onEdit} onDel={onDel} />
              </article>
            ))}
          </section>
        );
      })}
    </div>
  );
}

function List({ stories, epicName, onPrio, onStatus, onEdit, onDel }) {
  return (
    <div className="tablewrap">
      <table>
        <thead><tr><th>User story</th><th>Epic</th><th>Points</th><th>Priorité</th><th>Statut</th><th /></tr></thead>
        <tbody>
          {stories.map((s) => (
            <tr key={s.id} className={s.priorite}>
              <td className="title"><b>{s.titre}</b>
                {(s.enTantQue || s.jeVeux) && <small>En tant que {s.enTantQue || '…'}, je veux {s.jeVeux || '…'}{s.afinDe ? `, afin de ${s.afinDe}` : ''}</small>}
              </td>
              <td>{s.epicId ? epicName(s.epicId) : '—'}</td>
              <td>{s.storyPoints}</td>
              <td><select value={s.priorite} onChange={(e) => onPrio(s, e.target.value)}><Options map={PRI} /></select></td>
              <td><select value={s.status} onChange={(e) => onStatus(s, e.target.value)}><Options map={STA} /></select></td>
              <td><StoryActions s={s} onEdit={onEdit} onDel={onDel} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function Epics({ epics, onEdit, onDel }) {
  return (
    <div className="epics">
      {epics.map((e) => (
        <article key={e.id} className="epic">
          <h3>{e.titre}</h3>
          <p>{e.description || 'Pas de description.'}</p>
          <div className="meta"><span className="pts">{e.nbUserStories} user {e.nbUserStories > 1 ? 'stories' : 'story'}</span>
            <span className="mini"><button className="icon" title="Modifier" aria-label="Modifier" onClick={() => onEdit(e)}><Icon n="edit" /></button><button className="icon danger" title="Supprimer" aria-label="Supprimer" onClick={() => onDel(e)}><Icon n="trash" /></button></span>
          </div>
        </article>
      ))}
    </div>
  );
}

/* ---------- application ---------- */
export default function App() {
  const [projets, setProjets] = useState([]);
  const [backlogs, setBacklogs] = useState([]);
  const [sel, setSel] = useState(null);
  const [epics, setEpics] = useState([]);
  const [stories, setStories] = useState([]);
  const [view, setView] = useState('board');
  const [flt, setFlt] = useState({ priorite: '', status: '', epicId: '' });
  const [modal, setModal] = useState(null);
  const [err, setErr] = useState('');
  const [loaded, setLoaded] = useState(false);

  const run = useCallback(async (fn) => { try { setErr(''); await fn(); } catch (e) { setErr(e.message === 'Failed to fetch' ? "Impossible de joindre l'API (http://localhost:8080). Le back-end est-il démarré ?" : e.message); } }, []);

  const refresh = useCallback(async (pid) => {
    const [p, b] = await Promise.all([api.projets(), api.backlogs()]);
    const id = pid ?? p[0]?.id ?? null;
    const bl = b.find((x) => x.projetId === id);
    const [e, s] = bl ? await Promise.all([api.epics(bl.id), api.stories(bl.id)]) : [[], []];
    setProjets(p); setBacklogs(b); setSel(id); setEpics(e); setStories(s); setLoaded(true);
  }, []);

  useEffect(() => { run(() => refresh(null)); }, [run, refresh]);

  const projet = projets.find((p) => p.id === sel);
  const backlog = backlogs.find((b) => b.projetId === sel);
  const bid = backlog?.id;
  const act = (fn) => run(async () => { await fn(); await refresh(sel); });
  const epicName = (id) => epics.find((e) => e.id === id)?.titre ?? '';

  const shown = stories.filter((s) => (!flt.priorite || s.priorite === flt.priorite) && (!flt.status || s.status === flt.status) && (!flt.epicId || s.epicId === Number(flt.epicId)));
  const total = stories.reduce((n, s) => n + s.storyPoints, 0);
  const done = stories.filter((s) => s.status === 'DONE').reduce((n, s) => n + s.storyPoints, 0);

  const saveStory = (id) => (d) => act(async () => { await (id ? api.updStory(bid, id, d) : api.addStory(bid, d)); setModal(null); });
  const saveEpic = (id) => (d) => act(async () => { await (id ? api.updEpic(bid, id, d) : api.addEpic(bid, d)); setModal(null); });
  const delStory = (s) => confirm(`Supprimer « ${s.titre} » ?`) && act(() => api.delStory(bid, s.id));
  const delEpic = (e) => confirm(`Supprimer l'epic « ${e.titre} » ?`) && act(() => api.delEpic(bid, e.id));
  const renameBacklog = () => { const nom = prompt('Nom du backlog', backlog.nom); if (nom?.trim()) act(() => api.updBacklog(bid, { nom, projetId: sel })); };
  const delBacklog = () => confirm('Supprimer le backlog, ses epics et toutes ses user stories ?') && act(() => api.delBacklog(bid));

  return (
    <div className="app">
      <aside>
        <h1>Agile<br />Backlog</h1>
        <nav>
          {projets.map((p) => (
            <button key={p.id} className={p.id === sel ? 'on' : ''} onClick={() => run(() => refresh(p.id))}><Icon n="folder" />{p.titre}</button>
          ))}
        </nav>
        <button className="newproj" onClick={() => setModal({ t: 'projet' })}><Icon n="plus" /> Nouveau projet</button>
      </aside>

      <main>
        {err && <div className="error" role="alert">{err}<button onClick={() => setErr('')} aria-label="Fermer"><Icon n="close" /></button></div>}

        {!projet && loaded && (
          <div className="empty"><h2>Aucun projet pour l'instant</h2><p>Créez un projet pour commencer à structurer votre backlog.</p>
            <button className="primary" onClick={() => setModal({ t: 'projet' })}>Créer un projet</button></div>
        )}

        {projet && (
          <>
            <header>
              <div>
                <h2>{projet.titre}</h2>
                <p>{projet.description}</p>
                <small className="dates"><Icon n="calendar" s={14} />{fmt(projet.dateDebut)} → {fmt(projet.dateFin)}</small>
              </div>
              {backlog && <div className="bl"><b>{backlog.nom}</b>
                <button className="link" onClick={renameBacklog}><Icon n="edit" s={14} />Renommer</button>
                <button className="link danger" onClick={delBacklog}><Icon n="trash" s={14} />Supprimer</button></div>}
            </header>

            {!backlog ? (
              <div className="empty"><h2>Ce projet n'a pas encore de Product Backlog</h2>
                <p>Un backlog regroupe les epics et les user stories du projet.</p>
                <button className="primary" onClick={() => act(() => api.addBacklog({ nom: `Backlog ${projet.titre}`, projetId: sel }))}>Créer le Product Backlog</button></div>
            ) : (
              <>
                <div className="stats">
                  <div><b>{stories.length}</b> user stories</div>
                  <div><b>{epics.length}</b> epics</div>
                  <div><b>{done}</b> / {total} points terminés
                    <i className="bar"><i style={{ width: total ? `${(done / total) * 100}%` : 0 }} /></i></div>
                </div>

                <div className="toolbar">
                  <div className="tabs" role="tablist">
                    {[['board', 'Tableau', 'board'], ['list', 'Liste', 'list'], ['epics', 'Epics', 'layers']].map(([k, l, i]) => (
                      <button key={k} role="tab" aria-selected={view === k} className={view === k ? 'on' : ''} onClick={() => setView(k)}><Icon n={i} />{l}</button>
                    ))}
                  </div>
                  {view !== 'epics' && (
                    <div className="filters">
                      <select aria-label="Priorité" value={flt.priorite} onChange={(e) => setFlt({ ...flt, priorite: e.target.value })}><Options map={PRI} empty="Toutes priorités" /></select>
                      {view === 'list' && <select aria-label="Statut" value={flt.status} onChange={(e) => setFlt({ ...flt, status: e.target.value })}><Options map={STA} empty="Tous statuts" /></select>}
                      <select aria-label="Epic" value={flt.epicId} onChange={(e) => setFlt({ ...flt, epicId: e.target.value })}><Options map={Object.fromEntries(epics.map((e) => [e.id, e.titre]))} empty="Tous epics" /></select>
                    </div>
                  )}
                  {view === 'epics'
                    ? <button className="primary" onClick={() => setModal({ t: 'epic' })}><Icon n="plus" />Nouvel epic</button>
                    : <button className="primary" onClick={() => setModal({ t: 'story' })}><Icon n="plus" />Nouvelle user story</button>}
                </div>

                {view === 'epics' && (epics.length ? <Epics epics={epics} onEdit={(e) => setModal({ t: 'epic', v: e })} onDel={delEpic} />
                  : <div className="empty"><p>Aucun epic. Les epics regroupent des user stories autour d'un même thème.</p></div>)}

                {view !== 'epics' && (shown.length === 0
                  ? <div className="empty"><p>{stories.length ? 'Aucune user story ne correspond à ces filtres.' : 'Le backlog est vide. Ajoutez votre première user story.'}</p></div>
                  : view === 'board'
                    ? <Board stories={shown} epicName={epicName} onEdit={(s) => setModal({ t: 'story', v: s })} onDel={delStory}
                        onMove={(s, status) => act(() => api.updStory(bid, s.id, toReq(s, { status })))} />
                    : <List stories={shown} epicName={epicName} onEdit={(s) => setModal({ t: 'story', v: s })} onDel={delStory}
                        onPrio={(s, p) => act(() => api.prioriser(bid, s.id, p))}
                        onStatus={(s, status) => act(() => api.updStory(bid, s.id, toReq(s, { status })))} />)}
              </>
            )}
          </>
        )}
      </main>

      {modal?.t === 'projet' && <ProjetModal onClose={() => setModal(null)} onSave={(d) => run(async () => { const p = await api.addProjet(d); setModal(null); await refresh(p.id); })} />}
      {modal?.t === 'epic' && <EpicModal epic={modal.v} onClose={() => setModal(null)} onSave={saveEpic(modal.v?.id)} />}
      {modal?.t === 'story' && <StoryModal story={modal.v} epics={epics} onClose={() => setModal(null)} onSave={saveStory(modal.v?.id)} />}
    </div>
  );
}
