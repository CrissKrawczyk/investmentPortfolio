import { useTranslation } from "react-i18next";
import { Position } from "../../model/position"
import { NewTransactionPanel } from "../NewTransactionPanel/NewTransactionPanel";
import { useNavigate } from "react-router";

interface PositionElementProps {
    position: Position;
}

export const PositionElement = (props: PositionElementProps) => {
    const { name, id } = props.position
    const { t } = useTranslation("AccountPage")
    const navigate = useNavigate()

    const moveToPosition = (id: number) => {
        navigate(`position/${id}`)
    }

    return <div>
        <span onClick={() => moveToPosition(id)}>{t("position")}{name}</span>
        <NewTransactionPanel position={props.position} />
    </div>
}