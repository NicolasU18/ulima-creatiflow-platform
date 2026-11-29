// Campo de formulario con etiqueta y mensaje de error accesible.
export default function Field({ label, name, id: customId, error, required, as = 'input', children, ...props }) {
  const Tag = as;
  const id = customId || `f-${name}`;
  return (
    <div className="field">
      <label htmlFor={id}>{label}{required && ' *'}</label>
      <Tag id={id} name={name} aria-invalid={Boolean(error)} aria-describedby={error ? `${id}-err` : undefined} {...props}>
        {children}
      </Tag>
      {error && <span className="field-error" id={`${id}-err`}>{error}</span>}
    </div>
  );
}
