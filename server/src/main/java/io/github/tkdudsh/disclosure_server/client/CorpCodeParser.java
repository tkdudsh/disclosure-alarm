package io.github.tkdudsh.disclosure_server.client;

import io.github.tkdudsh.disclosure_server.client.dto.CorpCodeRow;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;

// Why: zip 풀기 + XML 읽기만 한다. DB·네트워크와 떨어져 있어 단위 테스트가 쉽다
public final class CorpCodeParser {

    private CorpCodeParser() { }

    public static List<CorpCodeRow> parse(byte[] zipBytes) {
        // Why: try-with-resources. 블록이 끝나면 스트림을 자동으로 닫는다
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            if (zip.getNextEntry() == null) {   // Why: zip 안 첫 파일(CORPCODE.xml)로 이동한다
                throw new IllegalStateException("zip 안에 파일이 없음");
            }
            return readXml(zip);
        } catch (IOException | XMLStreamException e) {
            throw new IllegalStateException("corpCode 파일을 읽지 못함", e);
        }
    }

    private static List<CorpCodeRow> readXml(InputStream in) throws XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        // Why: 외부 파일을 끌어오는 XML 공격(XXE)을 막는다. 우리 파일에는 DTD가 필요 없다
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        // Why: 글자가 여러 조각으로 나뉘어 오지 않고 한 덩어리로 오게 한다
        factory.setProperty(XMLInputFactory.IS_COALESCING, true);
        XMLStreamReader reader = factory.createXMLStreamReader(in, "UTF-8");

        List<CorpCodeRow> rows = new ArrayList<>();
        String corpCode = null;
        String corpName = null;
        String stockCode = null;
        StringBuilder text = new StringBuilder();

        while (reader.hasNext()) {
            int event = reader.next();   // Why: 다음 칸(여는 태그, 글자, 닫는 태그)으로 한 칸 이동

            if (event == XMLStreamConstants.START_ELEMENT) {
                text.setLength(0);       // Why: 새 태그가 시작되면 모아 둔 글자를 비운다
            } else if (event == XMLStreamConstants.CHARACTERS) {
                text.append(reader.getText());
            } else if (event == XMLStreamConstants.END_ELEMENT) {
                // Why: 닫는 태그에서 태그 이름을 보고, 지금까지 모은 글자를 해당 칸에 넣는다
                switch (reader.getLocalName()) {
                    case "corp_code" -> corpCode = text.toString().trim();
                    case "corp_name" -> corpName = text.toString().trim();
                    case "stock_code" -> stockCode = text.toString().trim();
                    case "list" -> {     // Why: </list>가 회사 한 곳의 끝. 한 줄을 완성해 담는다
                        rows.add(new CorpCodeRow(corpCode, corpName, stockCode));
                        corpCode = null;
                        corpName = null;
                        stockCode = null;
                    }
                    default -> { }        // Why: 영문 이름, 수정일 같은 다른 칸은 쓰지 않는다
                }
            }
        }
        reader.close();
        return rows;
    }
}