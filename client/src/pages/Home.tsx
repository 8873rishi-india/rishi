import { useMemo, useState } from "react";
import {
  ArrowRight,
  Check,
  Download,
  Github,
  Keyboard,
  FileText,
  Upload,
  Users,
  ClipboardPaste,
  FolderOpen,
  Trash2,
  Pencil,
  Pin,
  Lock,
  Menu,
  Play,
  ShieldCheck,
  Sparkles,
  X,
  Zap,
} from "lucide-react";

const rows = [
  ["Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"],
  ["A", "S", "D", "F", "G", "H", "J", "K", "L"],
  ["Z", "X", "C", "V", "B", "N", "M"],
];

const features = [
  {
    icon: Zap,
    number: "01",
    title: "Fast by design",
    body: "A focused keyboard surface with no clutter between you and the next word.",
  },
  {
    icon: Lock,
    number: "02",
    title: "Private at heart",
    body: "The original Android project stays lightweight and transparent — just the essentials.",
  },
  {
    icon: Keyboard,
    number: "03",
    title: "Familiar layout",
    body: "A clean QWERTY flow that feels natural from the very first tap.",
  },
];

export default function Home() {
  const [typed, setTyped] = useState("");
  const [menuOpen, setMenuOpen] = useState(false);
  const [activeKey, setActiveKey] = useState<string | null>(null);
  const [setName, setSetName] = useState("");
  const [txtFileName, setTxtFileName] = useState("");
  const [personNames, setPersonNames] = useState<string[]>([]);
  const [numberRow, setNumberRow] = useState(true);
  const [autoTyping, setAutoTyping] = useState(true);
  const [pasteEnabled, setPasteEnabled] = useState(false);
  const [showHeader, setShowHeader] = useState(true);
  const [headerBeforeLine, setHeaderBeforeLine] = useState(true);
  const [autoSpeed, setAutoSpeed] = useState("Medium");
  const [pasteSpeed, setPasteSpeed] = useState("Medium");
  const [headerName, setHeaderName] = useState("");
  const [prefixCode, setPrefixCode] = useState("@");
  const [nameBeforeTxt, setNameBeforeTxt] = useState(true);
  const [tagDelay, setTagDelay] = useState("3");
  const [taggedPerson, setTaggedPerson] = useState("");
  const [selectedPeople, setSelectedPeople] = useState<string[]>([]);
  const [replyText, setReplyText] = useState("Thanks for your message!");
  const [replyState, setReplyState] = useState<"idle" | "typing" | "sent">("idle");
  const [replyLog, setReplyLog] = useState<string[]>([]);

  const wordCount = useMemo(() => typed.trim() ? typed.trim().split(/\s+/).length : 0, [typed]);
  const workflowStage = replyState === "sent" ? 4 : replyState === "typing" ? 3 : selectedPeople.length ? 2 : personNames.length ? 1 : 0;

  const pressKey = (key: string) => {
    setActiveKey(key);
    window.setTimeout(() => setActiveKey(null), 140);
    setTyped((current) => `${current}${key.toLowerCase()}`);
  };

  const pressSpace = () => {
    setActiveKey("SPACE");
    window.setTimeout(() => setActiveKey(null), 140);
    setTyped((current) => `${current}${current && !current.endsWith(" ") ? " " : ""}`);
  };

  const handleBackspace = () => setTyped((current) => current.slice(0, -1));
  const cycleSpeed = (speed: string, setter: (value: string) => void) => {
    const values = ["Slow", "Medium", "Fast"];
    setter(values[(values.indexOf(speed) + 1) % values.length]);
  };
  const removeTxtFile = () => {
    setTxtFileName("");
    setPersonNames([]);
    setTaggedPerson("");
    setSelectedPeople([]);
    setReplyLog([]);
  };
  const togglePerson = (person: string) => {
    setSelectedPeople((current) => current.includes(person) ? current.filter((name) => name !== person) : [...current, person]);
  };
  const selectAllPeople = () => setSelectedPeople(selectedPeople.length === personNames.length ? [] : personNames);
  const sendTaggedReply = () => {
    const people = selectedPeople.length ? selectedPeople : [taggedPerson.trim() || setName.trim() || personNames[0] || "person"];
    setReplyState("typing");
    window.setTimeout(() => {
      setReplyState("sent");
      setReplyLog((current) => [...people.map((person) => `@${person}: ${replyText}`), ...current].slice(0, 8));
    }, Number(tagDelay) * 1000);
  };

  const handleTxtUpload = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;
    setTxtFileName(file.name);
    const reader = new FileReader();
    reader.onload = () => {
      const names = String(reader.result || "").split(/\r?\n/).map((line) => line.trim()).filter(Boolean);
      setPersonNames(names);
    };
    reader.readAsText(file);
  };

  return (
    <div className="site-shell">
      <header className="nav-wrap">
        <nav className="nav container">
          <a className="brand" href="#top" aria-label="RKRAJA Keyboard home">
            <span className="brand-mark"><Keyboard size={18} strokeWidth={2.5} /></span>
            <span>RKRAJA<span className="brand-muted">/</span>KEYBOARD</span>
          </a>
          <div className={`nav-links ${menuOpen ? "is-open" : ""}`}>
            <a href="#features" onClick={() => setMenuOpen(false)}>Features</a>
            <a href="#demo" onClick={() => setMenuOpen(false)}>Try it</a>
            <a href="#txt-upload" onClick={() => setMenuOpen(false)}>TXT sets</a>
            <a href="#install" onClick={() => setMenuOpen(false)}>Install</a>
            <a className="nav-github" href="https://github.com/8873rishi-india/rishi" target="_blank" rel="noreferrer"><Github size={15} /> GitHub</a>
          </div>
          <button className="menu-button" onClick={() => setMenuOpen(!menuOpen)} aria-label="Toggle menu">
            {menuOpen ? <X size={22} /> : <Menu size={22} />}
          </button>
        </nav>
      </header>

      <main id="top">
        <section className="hero container">
          <div className="hero-copy">
            <div className="eyebrow"><span className="eyebrow-dot" /> OPEN SOURCE AND ANDROID READY</div>
            <h1>Type like you<br /><em>mean it.</em></h1>
            <p className="hero-lede">RKRAJA Keyboard is a focused, fast, and familiar keyboard experience for Android. No noise. Just the keys you need.</p>
            <div className="hero-actions">
              <a className="button button-primary" href="#install">Get the keyboard <ArrowRight size={16} /></a>
              <a className="button button-ghost" href="#demo"><Play size={15} fill="currentColor" /> Try the demo</a>
            </div>
            <div className="trust-row"><ShieldCheck size={15} /> Lightweight Android app <span /> <Check size={15} /> Built for everyday typing</div>
          </div>
          <div className="hero-art" aria-label="Keyboard preview">
            <div className="sun-orb" />
            <div className="hero-card">
              <div className="hero-card-top"><span className="live-dot" /> LIVE PREVIEW <span className="hero-card-label">RK-01</span></div>
              <div className="hero-phone-screen">
                <span className="screen-label">YOUR NEXT THOUGHT</span>
                <strong>starts here<span className="cursor">|</span></strong>
              </div>
              <div className="mini-keyboard">
                {rows.slice(0, 3).map((row, rowIndex) => <div className="mini-row" key={rowIndex}>{row.map((key) => <span key={key}>{key}</span>)}</div>)}
                <div className="mini-row mini-space"><span>SPACE</span><span>↵</span></div>
              </div>
            </div>
            <div className="art-note note-top"><Sparkles size={14} /> Simple by default</div>
            <div className="art-note note-bottom">MADE FOR THE MOMENT <span>↗</span></div>
          </div>
        </section>

        <section className="marquee"><div className="marquee-inner"><span>LESS DISTRACTION</span><b>✳</b><span>MORE EXPRESSION</span><b>✳</b><span>LESS DISTRACTION</span><b>✳</b><span>MORE EXPRESSION</span></div></section>

        <section className="intro container" id="features">
          <div className="section-kicker">WHY RKRAJA</div>
          <div className="intro-heading"><h2>The keyboard should<br /><em>disappear.</em></h2><p>Good tools get out of the way. We kept RKRAJA Keyboard intentionally simple so your ideas can stay in focus.</p></div>
          <div className="feature-grid">{features.map(({ icon: Icon, number, title, body }) => <article className="feature-card" key={number}><div className="feature-icon"><Icon size={19} /></div><div className="feature-number">{number}</div><h3>{title}</h3><p>{body}</p></article>)}</div>
        </section>

        <section className="demo-section" id="demo">
          <div className="container demo-layout">
            <div className="demo-copy"><div className="section-kicker light">INTERACTIVE DEMO</div><h2>Feel the<br /><em>flow.</em></h2><p>Tap a few keys. This is the same clean QWERTY structure from the original Android project — brought to life in your browser.</p><div className="demo-stat"><strong>{wordCount}</strong><span>words explored</span></div></div>
            <div className="keyboard-panel">
              <div className="typing-bar"><span className="typing-prefix">rkraja://</span><span className="typed-value">{typed || "start typing..."}</span><button onClick={() => setTyped("")} aria-label="Clear typed text">×</button></div>
              <div className="keyboard-body">{rows.map((row, rowIndex) => <div className={`key-row row-${rowIndex}`} key={rowIndex}>{row.map((key) => <button className={`key ${activeKey === key ? "is-active" : ""}`} key={key} onClick={() => pressKey(key)}>{key}</button>)}</div>)}<div className="key-row last-row"><button className="key key-wide" onClick={handleBackspace}>⌫</button><button className={`key key-space ${activeKey === "SPACE" ? "is-active" : ""}`} onClick={pressSpace}>SPACE</button><button className="key key-wide" onClick={pressSpace}>↵</button></div></div>
              <div className="keyboard-caption"><span><span className="caption-dot" /> Interactive keyboard</span><span>QWERTY / EN</span></div>
            </div>
          </div>
        </section>

        <section className="txt-section container" id="txt-upload">
          <div className="section-kicker">PERSON NAME SET</div>
          <div className="txt-heading"><div><h2>Bring your<br /><em>people in.</em></h2><p>Give your TXT list a name, upload it, and keep every person set ready to use.</p></div><div className="txt-badge"><Users size={17} /> TXT / PERSONS</div></div>
          <div className="built-in-workflow">
            <div className="workflow-title"><div><span className="workflow-kicker">BUILT-IN WORKFLOW</span><h3>TXT to tagged reply</h3></div><span className="workflow-status">{replyState === "typing" ? "RUNNING" : replyState === "sent" ? "COMPLETED" : "READY"}</span></div>
            <div className="workflow-steps">{[["01", "Upload TXT"], ["02", "Select people"], ["03", "Add @ tag"], ["04", "Reply after delay"]].map(([number, label], index) => <div className={`workflow-step ${workflowStage >= index + 1 ? "done" : ""}`} key={number}><span>{workflowStage >= index + 1 ? "✓" : number}</span><strong>{label}</strong>{index < 3 && <i />}</div>)}</div>
            <p>Upload once, choose multiple names, then send the same reply workflow to every selected `@person`.</p>
          </div>
          <div className="txt-upload-grid">
            <div className="txt-form-card">
              <label>Set name<input value={setName} onChange={(event) => setSetName(event.target.value)} placeholder="e.g. My contacts" /></label>
              <label className="file-drop"><input type="file" accept=".txt,text/plain" onChange={handleTxtUpload} /><span className="file-icon"><Upload size={19} /></span><strong>{txtFileName || "Upload a TXT file"}</strong><small>{txtFileName ? "File ready to preview" : "One person name per line"}</small></label>
              <div className="control-list">
                <button className="control-toggle" onClick={() => setNumberRow(!numberRow)}><span>🔢 &nbsp; Number Row ON / OFF</span><i className={numberRow ? "is-on" : ""}><b /></i></button>
                <button className="control-toggle" onClick={() => setAutoTyping(!autoTyping)}><span>⌨️ &nbsp; Auto Typing ON / OFF</span><i className={autoTyping ? "is-on" : ""}><b /></i></button>
                <button className="control-toggle" onClick={() => setPasteEnabled(!pasteEnabled)}><span><ClipboardPaste size={18} /> Paste ON / OFF</span><i className={pasteEnabled ? "is-on" : ""}><b /></i></button>
                <button className="control-action" onClick={() => cycleSpeed(autoSpeed, setAutoSpeed)}><span>⌨️ &nbsp; AUTO TYPING SPEED</span><small>{autoSpeed}</small></button>
                <button className="control-action" onClick={() => cycleSpeed(pasteSpeed, setPasteSpeed)}><span><ClipboardPaste size={18} /> PASTE SPEED</span><small>{pasteSpeed}</small></button>
                <label className="prefix-field"><span><Pencil size={17} /> PREFIX CODE</span><input value={prefixCode} onChange={(event) => setPrefixCode(event.target.value)} placeholder="Optional prefix" /></label>
                <label className="prefix-field"><span><Pencil size={17} /> HEADER NAME</span><input value={headerName} onChange={(event) => setHeaderName(event.target.value)} placeholder="Set header name" /></label>
                <button className="control-toggle" onClick={() => setNameBeforeTxt(!nameBeforeTxt)}><span>🏷️ &nbsp; Name Before TXT Line</span><i className={nameBeforeTxt ? "is-on" : ""}><b /></i></button>
                <label className="prefix-field"><span><Pin size={17} /> TAG REPLY DELAY</span><select value={tagDelay} onChange={(event) => setTagDelay(event.target.value)}><option value="3">3 seconds</option><option value="4">4 seconds</option><option value="5">5 seconds</option></select></label>
                <button className="control-toggle" onClick={() => setShowHeader(!showHeader)}><span>📝 &nbsp; Show Header Above Keyboard</span><i className={showHeader ? "is-on" : ""}><b /></i></button>
                <button className="control-toggle" onClick={() => setHeaderBeforeLine(!headerBeforeLine)}><span><Pin size={18} /> Header Before TXT Line</span><i className={headerBeforeLine ? "is-on" : ""}><b /></i></button>
              </div>
              <div className="txt-button-row"><label className="control-action file-action"><input type="file" accept=".txt,text/plain" onChange={handleTxtUpload} /><span><FileText size={17} /> IMPORT TXT FILE</span></label><button className="control-action" onClick={() => setPersonNames((names) => [...names])}><span><FolderOpen size={17} /> CHECK TXT FILE</span></button><button className="control-action danger" onClick={removeTxtFile}><span><Trash2 size={17} /> REMOVE TXT FILE</span></button></div>
              <div className="txt-form-meta"><FileText size={14} /> {personNames.length ? `${personNames.length} names imported` : "TXT files only"}</div>
            </div>
            <div className="txt-preview-card"><div className="preview-top"><span>SET PREVIEW</span><span className="preview-status"><span className="caption-dot" /> READY</span></div><h3>{headerName || setName || "Untitled person set"}</h3>{prefixCode && <div className="prefix-preview">Tag: {prefixCode}{setName || "person"} · Reply delay: {tagDelay}s · {nameBeforeTxt ? "name before TXT" : "TXT only"}</div>}{personNames.length ? <div className="name-list">{personNames.slice(0, 6).map((name, index) => <div className="name-row" key={`${name}-${index}`}><span>{String(index + 1).padStart(2, "0")}</span><strong>{name}</strong></div>)}{personNames.length > 6 && <div className="more-names">+ {personNames.length - 6} more names</div>}</div> : <div className="empty-preview"><Users size={25} /><span>Your uploaded names will appear here.</span></div>}</div>
          </div>
          <div className="reply-console">
            <div className="reply-console-head"><div><div className="section-kicker light">TAGGED REPLY</div><h3>Reply to the right person.</h3></div><span className={`reply-pill ${replyState}`}><span /> {replyState === "typing" ? `WAITING ${tagDelay}S` : replyState === "sent" ? "REPLY SENT" : "READY"}</span></div>
            <div className="reply-fields"><div className="multi-tag-field"><div className="multi-tag-label"><span>Tag persons</span><button onClick={selectAllPeople}>{selectedPeople.length === personNames.length && personNames.length ? "Clear all" : "Select all"}</button></div><div className="person-picker">{personNames.length ? personNames.map((name, index) => <button className={`person-chip ${selectedPeople.includes(name) ? "selected" : ""}`} onClick={() => togglePerson(name)} key={`${name}-${index}`}><span>{selectedPeople.includes(name) ? "✓" : "@"}</span>{name}</button>) : <select value={taggedPerson} onChange={(event) => setTaggedPerson(event.target.value)}><option value="">Select a TXT person</option>{setName && <option value={setName}>{prefixCode}{setName}</option>}</select>}</div><small className="selected-count">{selectedPeople.length ? `${selectedPeople.length} persons selected` : "Select multiple persons from your TXT file"}</small></div><label>Reply message<textarea value={replyText} onChange={(event) => setReplyText(event.target.value)} rows={2} /></label><button className="button button-primary reply-button" onClick={sendTaggedReply} disabled={replyState === "typing"}>Send to {selectedPeople.length || 1} person{selectedPeople.length === 1 ? "" : "s"} <Pin size={15} /></button></div>
            {replyLog.length > 0 && <div className="reply-log">{replyLog.map((entry, index) => <div key={`${entry}-${index}`}><span>✓</span>{entry}</div>)}</div>}
          </div>
        </section>

        <section className="install-section container" id="install"><div className="install-card"><div><div className="section-kicker">READY WHEN YOU ARE</div><h2>Put better typing<br /><em>in your hands.</em></h2><p>Download the Android project, explore the source, and make RKRAJA Keyboard yours.</p></div><div className="install-actions"><a className="button button-primary" href="https://github.com/8873rishi-india/rishi/raw/refs/heads/main/legacy/RKRAJAKeyboard/app/build/outputs/apk/debug/app-debug.apk" download="RKRAJAKeyboard.apk"><Download size={16} /> Download APK</a><a className="button button-ghost install-source" href="https://github.com/8873rishi-india/rishi" target="_blank" rel="noreferrer"><Github size={15} /> View source on GitHub</a><div className="install-meta"><Check size={14} /> Open source <span /><Check size={14} /> Android native</div></div></div></section>
      </main>

      <footer className="footer container"><a className="brand" href="#top"><span className="brand-mark"><Keyboard size={16} /></span><span>RKRAJA<span className="brand-muted">/</span>KEYBOARD</span></a><span>BUILT FOR BETTER EVERYDAY TYPING · 2026</span><a href="https://github.com/8873rishi-india/rishi" target="_blank" rel="noreferrer"><Github size={16} /> Source</a></footer>
    </div>
  );
}
