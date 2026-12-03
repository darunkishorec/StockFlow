import './Table.css';

function Table({ children, className = '' }) {
  return (
    <div className="table-container">
      <table className={`table ${className}`}>
        {children}
      </table>
    </div>
  );
}

function TableHeader({ children }) {
  return <thead className="table-header">{children}</thead>;
}

function TableBody({ children }) {
  return <tbody className="table-body">{children}</tbody>;
}

function TableRow({ children, onClick, className = '' }) {
  return (
    <tr 
      className={`table-row ${onClick ? 'clickable' : ''} ${className}`}
      onClick={onClick}
    >
      {children}
    </tr>
  );
}

function TableHead({ children, sortable, onSort, className = '' }) {
  return (
    <th 
      className={`table-head ${sortable ? 'sortable' : ''} ${className}`}
      onClick={sortable ? onSort : undefined}
    >
      {children}
    </th>
  );
}

function TableCell({ children, className = '' }) {
  return <td className={`table-cell ${className}`}>{children}</td>;
}

Table.Header = TableHeader;
Table.Body = TableBody;
Table.Row = TableRow;
Table.Head = TableHead;
Table.Cell = TableCell;

export default Table;
