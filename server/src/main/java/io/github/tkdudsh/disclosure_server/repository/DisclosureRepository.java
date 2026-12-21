package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.DetailStatus;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

// DisclosureRepository.java
// Why: PK(접수번호)로 이미 저장한 공시인지는 기본 제공 existsById()로 확인한다
public interface DisclosureRepository extends JpaRepository<Disclosure, String> {

    // Why: 처리기가 있는 서식의 대기 공시만 오래된 순으로 20건 꺼낸다
    //      처리기가 없는 서식(유상증자 등)은 대기로 남겨 두고, 다음 단계에서 처리기를 추가하면 그때 꺼낸다
    // Why: @EntityGraph로 회사를 같이 불러온다. 트랜잭션 밖에서 회사 정보를 꺼내다 LazyInitializationException이 나는 것을 막는다
    @EntityGraph(attributePaths = "company")
    List<Disclosure> findTop20ByDetailStatusAndReportNameInOrderByRceptNoAsc(
            DetailStatus detailStatus, Collection<String> reportNames);
}