import { MathText } from './MathText';
import { cellAt, parseQuestionBlocks, type QuestionTable } from './questionBlocks';

/**
 * A question's body: prose, maths, and any table it carries.
 *
 * Matching questions arrive as a Word table; drawn as one, the pairing between the
 * columns is readable at a glance. Which cells line up is decided in `questionBlocks`,
 * shared in spirit with the apps' Kotlin so a question means the same thing everywhere.
 */
export function QuestionContent({ text }: { text: string }): JSX.Element {
  const blocks = parseQuestionBlocks(text);
  return (
    <>
      {blocks.map((block, index) =>
        block.kind === 'prose' ? (
          <MathText key={index} text={block.text} />
        ) : (
          <QuestionTableGrid key={index} table={block.table} />
        ),
      )}
    </>
  );
}

function QuestionTableGrid({ table }: { table: QuestionTable }): JSX.Element {
  return (
    <div className="question-table__scroll">
      <table className="question-table">
        {table.header.length > 0 ? (
          <thead>
            <tr>
              {table.header.map((cell, index) => (
                // A heading sits over the label/value pair it introduces.
                <th key={index} colSpan={table.headerSpan}>
                  <MathText text={cell} />
                </th>
              ))}
            </tr>
          </thead>
        ) : null}
        <tbody>
          {table.rows.map((row, rowIndex) => (
            <tr key={rowIndex}>
              {Array.from({ length: table.columnCount }, (_, column) => (
                <td key={column}>
                  <MathText text={cellAt(row, column)} />
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
