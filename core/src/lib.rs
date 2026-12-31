use std::collections::{BTreeMap, HashSet};
uniffi::setup_scaffolding!();

#[derive(Debug, Clone, Copy, PartialEq, Eq, PartialOrd, Ord, uniffi::Enum)]
pub enum Grain {
    Daily,
    Weekly,
    Monthly,
    Yearly,
}

#[derive(Debug, Clone, PartialEq, Eq, PartialOrd, Ord, uniffi::Record)]
pub struct Bucket {
    pub id: String,
    pub start: i64,
    pub end: i64,
    pub ms: i64,
    pub grain: Grain,
}
#[derive(Debug, uniffi::Record)]
pub struct Entry {
    pub id: String,
    pub ms: i64,
    pub percent: f64,
}

#[derive(Debug, uniffi::Record)]
pub struct Recap {
    pub grain: Grain,
    pub ordered: Vec<Entry>,
    pub sum: i64,
    pub start: i64,
    pub end: i64,
    pub narrative: String,
    pub duel: f32,
    pub gap_ms: i64,
    pub tied: bool,
}
#[derive(Debug, Clone, Copy, PartialEq, Eq, uniffi::Enum)]
pub enum VersusLeader {
    Mine,
    Theirs,
    Tie,
}

#[derive(Debug, Clone, PartialEq, Eq, uniffi::Record)]
pub struct Versus {
    pub leader: VersusLeader,
    pub delta_ms: i64,
}

#[derive(Debug, thiserror::Error, uniffi::Error)]
pub enum Problem {
    #[error("InvalidRange")]
    InvalidRange,
    #[error("InvalidDuration")]
    InvalidDuration,
    #[error("Overflow")]
    Overflow,
    #[error("Empty")]
    Empty,
    #[error("Conflict")]
    Conflict,
}

#[uniffi::export]
pub fn analyze(
    mut rows: Vec<Bucket>,
    allowed: Vec<String>,
    grain: Grain,
    start: i64,
    end: i64,
) -> Result<Recap, Problem> {
    use Problem::*;
    if start >= end {
        return Err(InvalidRange);
    }
    let ids: HashSet<_> = allowed.into_iter().collect();
    rows.retain(|r| r.grain == grain && ids.contains(&r.id));
    rows.sort_unstable();
    rows.dedup();
    let mut sums = BTreeMap::new();
    let mut sum = 0i64;
    for r in rows {
        if r.start >= r.end {
            return Err(InvalidRange);
        }
        if r.end <= start || r.start >= end {
            continue;
        }
        if r.start < start || r.end > end {
            return Err(InvalidRange);
        }
        if r.ms < 0 {
            return Err(InvalidDuration);
        }
        let (last, total) = sums.entry(r.id).or_insert((start, 0i64));
        if *last > r.start {
            return Err(Conflict);
        }
        *last = r.end;
        sum = sum.checked_add(r.ms).ok_or(Overflow)?;
        *total = total.checked_add(r.ms).ok_or(Overflow)?;
    }
    let mut ordered: Vec<_> = sums
        .into_iter()
        .filter(|(_, (_, ms))| *ms > 0)
        .map(|(id, (_, ms))| Entry {
            id,
            ms,
            percent: 100. * ms as f64 / sum as f64,
        })
        .collect();
    ordered.sort_by_key(|e| std::cmp::Reverse(e.ms));
    let top = ordered.first().ok_or(Empty)?.ms;
    let second = ordered.get(1).map_or(0, |e| e.ms);
    let tied = top == second;
    let narrative = if tied {
        "tie"
    } else if second == 0 {
        "solo"
    } else if top - second <= top / 20 {
        "close"
    } else if top >= 7200000 {
        "long"
    } else if top > sum / 2 {
        "major"
    } else {
        "mix"
    }
    .into();
    Ok(Recap {
        grain,
        ordered,
        sum,
        start,
        end,
        narrative,
        gap_ms: top - second,
        duel: top as f32 / (top + second) as f32,
        tied,
    })
}
// Friend duel only compares two explicit totals from the same period; UI validates period match.
#[uniffi::export]
pub fn versus(mine: i64, theirs: i64) -> Result<Versus, Problem> {
    if mine < 0 || theirs < 0 {
        return Err(Problem::InvalidDuration);
    }
    let delta_ms = mine.checked_sub(theirs).ok_or(Problem::Overflow)?;
    let leader = if mine > theirs {
        VersusLeader::Mine
    } else if theirs > mine {
        VersusLeader::Theirs
    } else {
        VersusLeader::Tie
    };
    Ok(Versus { leader, delta_ms })
}

// One observed window per source. Never imply continuous coverage.
#[uniffi::export]
pub fn windows(rows: Vec<Bucket>) -> Vec<Recap> {
    let ids: Vec<_> = rows.iter().map(|r| r.id.clone()).collect();
    let mut options = Vec::new();
    for grain in [Grain::Daily, Grain::Weekly, Grain::Monthly, Grain::Yearly] {
        let mut items = rows.iter().filter(|r| r.grain == grain);
        let Some(first) = items.next() else { continue };
        let (lo, hi) = items.fold((first.start, first.end), |(a, b), r| {
            (a.min(r.start), b.max(r.end))
        });
        if let Ok(recap) = analyze(rows.clone(), ids.clone(), grain, lo, hi) {
            options.push(recap)
        }
    }
    options.sort_by_key(|r| std::cmp::Reverse((i128::from(r.end) - i128::from(r.start), r.end)));
    options.dedup_by_key(|r| (r.start, r.end));
    options
}
#[cfg(test)]
mod tests {
    use super::*;
    use serde_json::{json, Value};
    fn grain(v: &Value) -> Grain {
        match v.as_str().unwrap() {
            "daily" => Grain::Daily,
            "weekly" => Grain::Weekly,
            "monthly" => Grain::Monthly,
            "yearly" => Grain::Yearly,
            _ => panic!(),
        }
    }
    #[test]
    fn vectors() {
        let cases: Vec<Value> =
            serde_json::from_str(include_str!("../../fixtures/cases.json")).unwrap();
        for c in cases {
            let rows = c["rows"]
                .as_array()
                .unwrap()
                .iter()
                .map(|r| Bucket {
                    id: r[0].as_str().unwrap().into(),
                    start: r[1].as_i64().unwrap(),
                    end: r[2].as_i64().unwrap(),
                    ms: r[3].as_i64().unwrap(),
                    grain: grain(&r[4]),
                })
                .collect();
            let result = analyze(
                rows,
                serde_json::from_value(c["allowed"].clone()).unwrap(),
                grain(&c["grain"]),
                c["range"][0].as_i64().unwrap(),
                c["range"][1].as_i64().unwrap(),
            );
            let got = match result {
                Err(e) => json!(e.to_string()),
                Ok(r) => json!(r.ordered.iter().map(|e| (&e.id, e.ms)).collect::<Vec<_>>()),
            };
            assert_eq!(got, c["expected"], "{}", c["name"]);
        }
    }
    #[test]
    fn prefers_fine_grain_at_equal_coverage() {
        let mut rows = vec![];
        for grain in [Grain::Yearly, Grain::Weekly, Grain::Monthly, Grain::Daily] {
            rows.push(Bucket {
                id: "A".into(),
                start: if grain == Grain::Daily { 86400000 } else { 0 },
                end: 112380000,
                ms: if grain == Grain::Daily {
                    1425000
                } else {
                    10292000
                },
                grain,
            });
        }
        let options = windows(rows);
        assert_eq!(options.len(), 2);
        assert_eq!(options[0].grain, Grain::Weekly);
        assert_eq!(options[0].sum, 10292000);
        assert_eq!(options[1].sum, 1425000);
    }

    #[test]
    fn privacy_changes_comment_and_duel() {
        let rows: Vec<_> = ["C", "B", "A"]
            .into_iter()
            .map(|id| Bucket {
                id: id.into(),
                start: 0,
                end: 100,
                ms: if id == "C" { 20 } else { 10 },
                grain: Grain::Daily,
            })
            .collect();
        let all = windows(rows.clone());
        assert_eq!(all[0].narrative, "mix");
        let pair = analyze(rows, vec!["B".into(), "A".into()], Grain::Daily, 0, 100).unwrap();
        assert_eq!(pair.narrative, "tie");
        assert_eq!(pair.ordered[0].id, "A");
        assert_eq!(pair.ordered[0].percent, 50.);
        assert_eq!(pair.duel, 0.5);
    }

    #[test]
    fn versus_compares_totals() {
        let mine = versus(900, 400).unwrap();
        assert_eq!(mine.leader, VersusLeader::Mine);
        assert_eq!(mine.delta_ms, 500);
        let theirs = versus(100, 250).unwrap();
        assert_eq!(theirs.leader, VersusLeader::Theirs);
        assert_eq!(theirs.delta_ms, -150);
        let tie = versus(500, 500).unwrap();
        assert_eq!(tie.leader, VersusLeader::Tie);
        assert_eq!(tie.delta_ms, 0);
        assert!(matches!(versus(-1, 0), Err(Problem::InvalidDuration)));
    }

    #[test]
    fn close_finish_is_private_to_selection() {
        let rows: Vec<_> = [1000, 960]
            .into_iter()
            .enumerate()
            .map(|(i, ms)| Bucket {
                id: i.to_string(),
                start: 0,
                end: 5000,
                ms,
                grain: Grain::Daily,
            })
            .collect();
        let pair = windows(rows.clone());
        assert_eq!(pair[0].gap_ms, 40);
        assert_eq!(pair[0].narrative, "close");
        assert_eq!(
            analyze(rows, vec!["1".into()], Grain::Daily, 0, 5000)
                .unwrap()
                .narrative,
            "solo"
        );
    }
}
